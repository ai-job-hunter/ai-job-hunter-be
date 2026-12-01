package com.aijobhunter.service;

import com.aijobhunter.domain.application.Application;
import com.aijobhunter.domain.platform.PlatformConnection;
import com.aijobhunter.domain.platform.PlatformConnectionRepository;
import com.aijobhunter.domain.platform.PlatformTask;
import com.aijobhunter.domain.platform.PlatformTaskRepository;
import com.aijobhunter.domain.user.User;
import com.aijobhunter.domain.user.UserRepository;
import com.aijobhunter.dto.CreateJobRequest;
import com.aijobhunter.dto.JobDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * V2 平台连接与任务：MOCK + 本机导入 JD（不建独立 agent 仓、不爬站）。
 */
@Service
@RequiredArgsConstructor
public class PlatformService {

    private static final Set<String> ALLOWED_PLATFORMS = Set.of("MOCK", "LIEPIN", "BOSS");
    private static final Set<String> ALLOWED_ACTIONS = Set.of(
            "SYNC_JOBS", "DRAFT_GREET", "FILL_REPLY", "MARK_APPLIED", "IMPORT_CHAT", "SUGGEST_REPLY",
            "UPDATE_APP_STATUS");

    private final PlatformConnectionRepository connectionRepository;
    private final PlatformTaskRepository taskRepository;
    private final JobService jobService;
    private final ApplicationService applicationService;
    private final ConversationService conversationService;
    private final UserRepository userRepository;

    @Transactional
    public Map<String, Object> createConnection(String userId, String platform) {
        String p = normalizePlatform(platform);
        if ("BOSS".equals(p) || "LIEPIN".equals(p)) {
            throw new IllegalArgumentException(
                    "平台「" + p + "」尚未开放接入；请先用 MOCK 走通半自动流程");
        }
        PlatformConnection existing = connectionRepository.findByUserIdAndPlatform(userId, p).orElse(null);
        if (existing != null) {
            existing.setStatus(PlatformConnection.ConnectionStatus.CONNECTED);
            Map<String, Object> meta = existing.getMeta() == null ? new HashMap<>() : new HashMap<>(existing.getMeta());
            meta.put("note", "mock 连接（无真实账号；可导入 JD）");
            existing.setMeta(meta);
            existing = connectionRepository.save(existing);
            return connectionDto(existing);
        }
        PlatformConnection conn = PlatformConnection.builder()
                .userId(userId)
                .platform(p)
                .status(PlatformConnection.ConnectionStatus.CONNECTED)
                .meta(Map.of("note", "mock 连接（无真实账号；可导入 JD）"))
                .build();
        return connectionDto(connectionRepository.save(conn));
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> listConnections(String userId) {
        return connectionRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(this::connectionDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public Map<String, Object> createTask(
            String userId,
            String connectionId,
            String action,
            String mode,
            String rawDescription,
            String title,
            String companyName,
            String draftText,
            String jobId,
            String resumeId,
            String applyNote,
            String hrName,
            String chatText,
            String conversationId,
            String applicationId,
            String targetStatus) {
        if (connectionId == null || connectionId.isBlank()) {
            throw new IllegalArgumentException("请选择平台连接");
        }
        PlatformConnection conn = connectionRepository.findByIdAndUserId(connectionId, userId)
                .orElseThrow(() -> new IllegalArgumentException("平台连接不存在"));
        if (conn.getStatus() != PlatformConnection.ConnectionStatus.CONNECTED) {
            throw new IllegalArgumentException("平台未连接");
        }
        String act = normalizeAction(action);
        PlatformTask.TaskMode taskMode = parseMode(mode);

        Map<String, Object> request = new LinkedHashMap<>();
        request.put("platform", conn.getPlatform());
        if ("SYNC_JOBS".equals(act)) {
            if (rawDescription == null || rawDescription.isBlank()) {
                throw new IllegalArgumentException("导入岗位请粘贴 JD 原文");
            }
            request.put("hint", "确认后将 JD 写入岗位列表（source=IMPORT），不访问招聘站");
            request.put("rawDescription", rawDescription.trim());
            if (title != null && !title.isBlank()) {
                request.put("title", title.trim());
            }
            if (companyName != null && !companyName.isBlank()) {
                request.put("companyName", companyName.trim());
            }
        } else if ("DRAFT_GREET".equals(act) || "FILL_REPLY".equals(act)) {
            if (draftText == null || draftText.isBlank()) {
                throw new IllegalArgumentException("请填写要复制的话术");
            }
            request.put("hint", "确认后返回话术，前端可复制到招聘 App（不代发）");
            request.put("draftText", draftText.trim());
        } else if ("MARK_APPLIED".equals(act)) {
            if (jobId == null || jobId.isBlank()) {
                throw new IllegalArgumentException("标记已投递请选择岗位");
            }
            if (resumeId == null || resumeId.isBlank()) {
                throw new IllegalArgumentException("标记已投递请选择简历");
            }
            request.put("hint", "确认后写入投递看板（SUBMITTED），不访问招聘站");
            request.put("jobId", jobId.trim());
            request.put("resumeId", resumeId.trim());
            if (applyNote != null && !applyNote.isBlank()) {
                request.put("applyNote", applyNote.trim());
            }
        } else if ("IMPORT_CHAT".equals(act)) {
            if (chatText == null || chatText.isBlank()) {
                throw new IllegalArgumentException("导入会话请粘贴聊天内容");
            }
            request.put("hint", "确认后写入沟通列表；行前缀 HR:/我: 可区分方向");
            request.put("chatText", chatText.trim());
            if (jobId != null && !jobId.isBlank()) {
                request.put("jobId", jobId.trim());
            }
            if (hrName != null && !hrName.isBlank()) {
                request.put("hrName", hrName.trim());
            }
        } else if ("SUGGEST_REPLY".equals(act)) {
            if (conversationId == null || conversationId.isBlank()) {
                throw new IllegalArgumentException("请选择要生成回复的会话");
            }
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new IllegalArgumentException("用户不存在"));
            Map<String, Object> suggest = conversationService.suggestedReply(userId, user, conversationId.trim());
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> suggestions = suggest.get("suggestions") instanceof List<?> list
                    ? (List<Map<String, Object>>) list
                    : List.of();
            String text = "";
            if (!suggestions.isEmpty() && suggestions.get(0) != null && suggestions.get(0).get("content") != null) {
                text = suggestions.get(0).get("content").toString().trim();
            }
            if (text.isEmpty()) {
                throw new IllegalStateException("未能生成推荐回复");
            }
            request.put("hint", "确认后复制推荐回复到剪贴板（不代发）");
            request.put("conversationId", conversationId.trim());
            request.put("draftText", text);
            request.put("suggestedPreview", text.length() > 80 ? text.substring(0, 80) + "…" : text);
        } else if ("UPDATE_APP_STATUS".equals(act)) {
            if (applicationId == null || applicationId.isBlank()) {
                throw new IllegalArgumentException("推进状态请选择投递记录");
            }
            if (targetStatus == null || targetStatus.isBlank()) {
                throw new IllegalArgumentException("请选择目标状态");
            }
            // 校验投递归属 + 状态枚举（非法状态在此失败，避免建出无效待确认任务）
            Map<String, Object> existing = applicationService.get(userId, applicationId.trim());
            String normalizedStatus = targetStatus.trim().toUpperCase(Locale.ROOT);
            try {
                Application.ApplicationStatus.valueOf(normalizedStatus);
            } catch (Exception e) {
                throw new IllegalArgumentException("不支持的状态: " + targetStatus);
            }
            request.put("hint", "确认后更新投递看板状态（不访问招聘站）；同状态也可再记时间线");
            request.put("applicationId", applicationId.trim());
            request.put("targetStatus", normalizedStatus);
            request.put("currentStatus", existing.get("status"));
            if (applyNote != null && !applyNote.isBlank()) {
                request.put("note", applyNote.trim());
            }
        } else {
            request.put("hint", "mock：确认后仅标记完成，不会访问真实招聘站");
        }

        PlatformTask task = PlatformTask.builder()
                .userId(userId)
                .connectionId(conn.getId())
                .action(act)
                .mode(taskMode)
                .status(PlatformTask.TaskStatus.NEED_CONFIRM)
                .request(request)
                .build();
        return taskDto(taskRepository.save(task));
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> listTasks(String userId) {
        return taskRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(this::taskDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public Map<String, Object> confirmTask(String userId, String taskId) {
        PlatformTask task = taskRepository.findByIdAndUserId(taskId, userId)
                .orElseThrow(() -> new IllegalArgumentException("任务不存在"));
        if (task.getStatus() != PlatformTask.TaskStatus.NEED_CONFIRM
                && task.getStatus() != PlatformTask.TaskStatus.PENDING) {
            throw new IllegalStateException("当前状态不可确认: " + task.getStatus());
        }
        task.setStatus(PlatformTask.TaskStatus.RUNNING);
        taskRepository.save(task);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("mock", true);
        result.put("action", task.getAction());

        try {
            if ("SYNC_JOBS".equals(task.getAction())) {
                Map<String, Object> req = task.getRequest() == null ? Map.of() : task.getRequest();
                Object raw = req.get("rawDescription");
                if (raw == null || raw.toString().isBlank()) {
                    throw new IllegalArgumentException("任务缺少 JD 原文，无法导入");
                }
                CreateJobRequest jobReq = new CreateJobRequest();
                jobReq.setRawDescription(raw.toString());
                jobReq.setAnalyze(Boolean.FALSE);
                if (req.get("title") != null) {
                    jobReq.setTitle(req.get("title").toString());
                }
                if (req.get("companyName") != null) {
                    jobReq.setCompanyName(req.get("companyName").toString());
                }
                JobDTO job = jobService.createImported(userId, jobReq);
                result.put("message", "已导入岗位：" + job.getTitle());
                result.put("syncedJobs", 1);
                result.put("jobId", job.getId());
                result.put("jobTitle", job.getTitle());
            } else if ("DRAFT_GREET".equals(task.getAction()) || "FILL_REPLY".equals(task.getAction())) {
                Map<String, Object> req = task.getRequest() == null ? Map.of() : task.getRequest();
                Object draft = req.get("draftText");
                if (draft == null || draft.toString().isBlank()) {
                    throw new IllegalArgumentException("任务缺少话术内容");
                }
                String text = draft.toString();
                result.put("clipboardText", text);
                result.put("message", "话术已就绪，请复制到招聘 App");
                result.put("syncedJobs", 0);
            } else if ("SUGGEST_REPLY".equals(task.getAction())) {
                Map<String, Object> req = task.getRequest() == null ? Map.of() : task.getRequest();
                Object draft = req.get("draftText");
                Object cid = req.get("conversationId");
                if (draft == null || draft.toString().isBlank()) {
                    throw new IllegalArgumentException("任务缺少话术内容");
                }
                if (cid == null || cid.toString().isBlank()) {
                    throw new IllegalArgumentException("任务缺少会话");
                }
                String text = draft.toString();
                Map<String, Object> msg = conversationService.sendSuggested(userId, cid.toString(), text);
                result.put("clipboardText", text);
                result.put("message", "已记入会话并就绪复制（请粘贴到招聘 App，不代发）");
                result.put("conversationId", cid.toString());
                result.put("messageId", msg.get("id"));
                result.put("syncedJobs", 0);
            } else if ("MARK_APPLIED".equals(task.getAction())) {
                Map<String, Object> req = task.getRequest() == null ? Map.of() : task.getRequest();
                Object jid = req.get("jobId");
                Object rid = req.get("resumeId");
                if (jid == null || jid.toString().isBlank() || rid == null || rid.toString().isBlank()) {
                    throw new IllegalArgumentException("任务缺少岗位或简历");
                }
                Object noteObj = req.get("applyNote");
                String note = noteObj == null ? null : noteObj.toString();
                Map<String, Object> app = applicationService.create(
                        userId, jid.toString(), rid.toString(), note);
                result.put("message", "已记入投递看板");
                result.put("applicationId", app.get("id"));
                result.put("jobId", jid.toString());
                result.put("syncedJobs", 0);
            } else if ("UPDATE_APP_STATUS".equals(task.getAction())) {
                Map<String, Object> req = task.getRequest() == null ? Map.of() : task.getRequest();
                Object aid = req.get("applicationId");
                Object st = req.get("targetStatus");
                if (aid == null || aid.toString().isBlank() || st == null || st.toString().isBlank()) {
                    throw new IllegalArgumentException("任务缺少投递或目标状态");
                }
                Object noteObj = req.get("note");
                String note = noteObj == null ? null : noteObj.toString();
                Map<String, Object> updated = applicationService.updateStatus(
                        userId, aid.toString(), st.toString(), note);
                result.put("message", "已更新投递状态：" + updated.get("status"));
                result.put("applicationId", updated.get("id"));
                result.put("status", updated.get("status"));
                result.put("syncedJobs", 0);
            } else if ("IMPORT_CHAT".equals(task.getAction())) {
                Map<String, Object> req = task.getRequest() == null ? Map.of() : task.getRequest();
                Object chat = req.get("chatText");
                if (chat == null || chat.toString().isBlank()) {
                    throw new IllegalArgumentException("任务缺少聊天内容");
                }
                Object jid = req.get("jobId");
                Object hr = req.get("hrName");
                Map<String, Object> conv = conversationService.importFromPaste(
                        userId,
                        jid == null ? null : jid.toString(),
                        hr == null ? null : hr.toString(),
                        chat.toString());
                result.put("message", "已导入会话：" + conv.getOrDefault("hrName", "HR"));
                result.put("conversationId", conv.get("id"));
                result.put("importedMessages", conv.get("importedMessages"));
                result.put("syncedJobs", 0);
            } else {
                result.put("message", "mock 已完成：" + task.getAction());
                result.put("syncedJobs", 0);
            }
            task.setResult(result);
            task.setError(null);
            task.setStatus(PlatformTask.TaskStatus.DONE);
        } catch (RuntimeException e) {
            task.setError(e.getMessage());
            task.setStatus(PlatformTask.TaskStatus.FAILED);
            result.put("message", e.getMessage());
            task.setResult(result);
            task = taskRepository.save(task);
            if (e instanceof IllegalArgumentException || e instanceof IllegalStateException) {
                throw e;
            }
            throw new IllegalStateException(e.getMessage() == null ? "任务执行失败" : e.getMessage(), e);
        }

        task = taskRepository.save(task);

        if (task.getConnectionId() != null) {
            connectionRepository.findByIdAndUserId(task.getConnectionId(), userId).ifPresent(c -> {
                c.setLastSyncAt(LocalDateTime.now());
                connectionRepository.save(c);
            });
        }
        return taskDto(task);
    }

    private static String normalizePlatform(String platform) {
        if (platform == null || platform.isBlank()) {
            throw new IllegalArgumentException("请指定平台（如 MOCK）");
        }
        String p = platform.trim().toUpperCase(Locale.ROOT);
        if (!ALLOWED_PLATFORMS.contains(p)) {
            throw new IllegalArgumentException("不支持的平台: " + platform);
        }
        return p;
    }

    private static String normalizeAction(String action) {
        if (action == null || action.isBlank()) {
            throw new IllegalArgumentException("请指定任务动作");
        }
        String a = action.trim().toUpperCase(Locale.ROOT);
        if (!ALLOWED_ACTIONS.contains(a)) {
            throw new IllegalArgumentException("不支持的动作: " + action);
        }
        return a;
    }

    private static PlatformTask.TaskMode parseMode(String mode) {
        if (mode == null || mode.isBlank()) {
            return PlatformTask.TaskMode.SEMI_AUTO;
        }
        try {
            PlatformTask.TaskMode m = PlatformTask.TaskMode.valueOf(mode.trim().toUpperCase(Locale.ROOT));
            if (m == PlatformTask.TaskMode.FULL_AUTO) {
                throw new IllegalArgumentException("当前仅支持 SEMI_AUTO");
            }
            return m;
        } catch (IllegalArgumentException e) {
            if (e.getMessage() != null && e.getMessage().contains("SEMI_AUTO")) {
                throw e;
            }
            throw new IllegalArgumentException("不支持的模式: " + mode);
        }
    }

    private Map<String, Object> connectionDto(PlatformConnection c) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", c.getId());
        m.put("platform", c.getPlatform());
        m.put("status", c.getStatus() == null ? null : c.getStatus().name());
        m.put("meta", c.getMeta());
        m.put("lastSyncAt", c.getLastSyncAt());
        m.put("createdAt", c.getCreatedAt());
        return m;
    }

    private Map<String, Object> taskDto(PlatformTask t) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", t.getId());
        m.put("connectionId", t.getConnectionId());
        m.put("action", t.getAction());
        m.put("mode", t.getMode() == null ? null : t.getMode().name());
        m.put("status", t.getStatus() == null ? null : t.getStatus().name());
        m.put("request", t.getRequest());
        m.put("result", t.getResult());
        m.put("error", t.getError());
        m.put("createdAt", t.getCreatedAt());
        m.put("updatedAt", t.getUpdatedAt());
        return m;
    }
}
