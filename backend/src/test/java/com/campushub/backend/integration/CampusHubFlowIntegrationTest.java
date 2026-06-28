package com.campushub.backend.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
class CampusHubFlowIntegrationTest {

    private static final AtomicInteger COUNTER = new AtomicInteger(1000);

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void fullCampusHelpFlowWorks() throws Exception {
        UserSession admin = registerAndLogin("admin", "ADMIN");
        UserSession requester = registerAndLogin("req", "USER");
        UserSession provider = registerAndLogin("pro", "USER");

        long taskId = createTask(requester.accessToken(), "快递代取-" + COUNTER.getAndIncrement());
        auditTask(taskId, admin.accessToken(), "APPROVED");

        mockMvc.perform(get("/api/tasks")
                        .param("keyword", "快递代取")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.records[0].taskId").value((int) taskId));

        long orderId = readData(postJson("/api/tasks/" + taskId + "/accept", "{}", provider.accessToken()))
                .path("orderId").asLong();

        postJson("/api/orders/" + orderId + "/completion", """
                {
                  "proofs": [
                    {
                      "proofType": "TEXT",
                      "contentText": "已送到宿舍楼下"
                    }
                  ],
                  "remark": "请确认"
                }
                """, provider.accessToken())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.orderStatus").value("PENDING_CONFIRM"));

        postJson("/api/orders/" + orderId + "/confirmation", """
                {
                  "approved": true,
                  "remark": "已收到"
                }
                """, requester.accessToken())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.orderStatus").value("COMPLETED"));

        postJson("/api/orders/" + orderId + "/reviews", """
                {
                  "revieweeId": %d,
                  "rating": 5,
                  "content": "靠谱"
                }
                """.formatted(provider.userId()), requester.accessToken())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.rating").value(5));

        postJson("/api/orders/" + orderId + "/reviews", """
                {
                  "revieweeId": %d,
                  "rating": 5,
                  "content": "沟通清晰"
                }
                """.formatted(requester.userId()), provider.accessToken())
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/notifications")
                        .header("Authorization", "Bearer " + requester.accessToken())
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(4));
    }

    @Test
    void unauthenticatedTaskCreationIsRejected() throws Exception {
        postJson("/api/tasks", taskJson("未登录任务"), null)
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHORIZED"));
    }

    @Test
    void duplicateAcceptIsRejected() throws Exception {
        UserSession admin = registerAndLogin("admin2", "ADMIN");
        UserSession requester = registerAndLogin("req2", "USER");
        UserSession firstProvider = registerAndLogin("pro2", "USER");
        UserSession secondProvider = registerAndLogin("pro3", "USER");

        long taskId = createTask(requester.accessToken(), "重复接单测试-" + COUNTER.getAndIncrement());
        auditTask(taskId, admin.accessToken(), "APPROVED");

        postJson("/api/tasks/" + taskId + "/accept", "{}", firstProvider.accessToken())
                .andExpect(status().isOk());

        postJson("/api/tasks/" + taskId + "/accept", "{}", secondProvider.accessToken())
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("TASK_NOT_OPEN"));
    }

    @Test
    void orderManagementEndpointsReturnRequesterAndProviderViews() throws Exception {
        UserSession admin = registerAndLogin("mgradmin", "ADMIN");
        UserSession requester = registerAndLogin("mgrreq", "USER");
        UserSession provider = registerAndLogin("mgrpro", "USER");

        long taskId = createTask(requester.accessToken(), "订单管理测试-" + COUNTER.getAndIncrement());
        auditTask(taskId, admin.accessToken(), "APPROVED");
        long orderId = readData(postJson("/api/tasks/" + taskId + "/accept", "{}", provider.accessToken()))
                .path("orderId").asLong();

        mockMvc.perform(get("/api/me/requester-tasks")
                        .header("Authorization", "Bearer " + requester.accessToken())
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.records[0].taskId").value((int) taskId))
                .andExpect(jsonPath("$.data.records[0].orderId").value((int) orderId))
                .andExpect(jsonPath("$.data.records[0].providerId").value((int) provider.userId()));

        mockMvc.perform(get("/api/me/provider-orders")
                        .header("Authorization", "Bearer " + provider.accessToken())
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.records[0].taskId").value((int) taskId))
                .andExpect(jsonPath("$.data.records[0].orderId").value((int) orderId))
                .andExpect(jsonPath("$.data.records[0].requesterId").value((int) requester.userId()));
    }

    @Test
    void pendingTasksStayHiddenUntilAdminApproves() throws Exception {
        UserSession admin = registerAndLogin("auditadmin", "ADMIN");
        UserSession requester = registerAndLogin("auditreq", "USER");

        String hiddenKeyword = "audit-hidden-" + COUNTER.getAndIncrement();
        long taskId = createTask(requester.accessToken(), hiddenKeyword);

        mockMvc.perform(get("/api/tasks")
                        .param("keyword", hiddenKeyword)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(0));

        auditTask(taskId, admin.accessToken(), "APPROVED");

        mockMvc.perform(get("/api/tasks")
                        .param("keyword", hiddenKeyword)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.records[0].taskId").value((int) taskId));
    }

    @Test
    void adminTaskAuditPageOnlyShowsPendingTasksByDefault() throws Exception {
        UserSession admin = registerAndLogin("taskadmin", "ADMIN");
        UserSession requester = registerAndLogin("taskreq", "USER");

        long pendingTaskId = createTask(requester.accessToken(), "pending-only-" + COUNTER.getAndIncrement());
        long approvedTaskId = createTask(requester.accessToken(), "approved-only-" + COUNTER.getAndIncrement());
        auditTask(approvedTaskId, admin.accessToken(), "APPROVED");

        mockMvc.perform(get("/api/admin/tasks")
                        .header("Authorization", "Bearer " + admin.accessToken())
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.records[0].taskId").value((int) pendingTaskId))
                .andExpect(jsonPath("$.data.records[0].businessStatus").value("PENDING_AUDIT"))
                .andExpect(jsonPath("$.data.records[0].auditStatus").value("PENDING"));
    }

    @Test
    void adminCanResolveDisputeAndNotifyBothSides() throws Exception {
        UserSession admin = registerAndLogin("judge", "ADMIN");
        UserSession requester = registerAndLogin("disreq", "USER");
        UserSession provider = registerAndLogin("dispro", "USER");

        long taskId = createTask(requester.accessToken(), "争议处理测试-" + COUNTER.getAndIncrement());
        auditTask(taskId, admin.accessToken(), "APPROVED");
        long orderId = readData(postJson("/api/tasks/" + taskId + "/accept", "{}", provider.accessToken()))
                .path("orderId").asLong();

        postJson("/api/orders/" + orderId + "/completion", """
                {
                  "proofs": [
                    {
                      "proofType": "TEXT",
                      "contentText": "已放到指定地点"
                    }
                  ],
                  "remark": "请确认"
                }
                """, provider.accessToken())
                .andExpect(status().isOk());

        postJson("/api/orders/" + orderId + "/confirmation", """
                {
                  "approved": false,
                  "remark": "未收到",
                  "disputeReason": "现场未看到物品"
                }
                """, requester.accessToken())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.orderStatus").value("DISPUTED"));

        postJson("/api/admin/disputes/" + orderId + "/resolve", """
                {
                  "providerAtFault": true,
                  "resolution": "经管理员核验，接单者未按要求完成任务。"
                }
                """, admin.accessToken())
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/orders/" + orderId)
                        .header("Authorization", "Bearer " + requester.accessToken())
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.orderStatus").value("CANCELLED"))
                .andExpect(jsonPath("$.data.taskStatus").value("CANCELLED"));

        mockMvc.perform(get("/api/notifications")
                        .header("Authorization", "Bearer " + requester.accessToken())
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].notificationType").value("DISPUTE_RESOLVED"));
    }

    private UserSession registerAndLogin(String prefix, String role) throws Exception {
        String studentNo = "2024" + COUNTER.getAndIncrement();
        postJson("/api/auth/register", """
                {
                  "studentNo": "%s",
                  "password": "Password123",
                  "nickname": "%s用户",
                  "college": "计算机学院",
                  "phone": "13800000000",
                  "role": "%s"
                }
                """.formatted(studentNo, prefix, role), null)
                .andExpect(status().isOk());

        JsonNode data = readData(postJson("/api/auth/login", """
                {
                  "studentNo": "%s",
                  "password": "Password123",
                  "role": "%s"
                }
                """.formatted(studentNo, role), null));
        return new UserSession(data.path("userId").asLong(), data.path("accessToken").asText());
    }

    private long createTask(String accessToken, String title) throws Exception {
        JsonNode data = readData(postJson("/api/tasks", taskJson(title), accessToken));
        return data.path("taskId").asLong();
    }

    private void auditTask(long taskId, String adminAccessToken, String auditStatus) throws Exception {
        postJson("/api/admin/tasks/" + taskId + "/audit", """
                {
                  "auditStatus": "%s",
                  "remark": "测试审核"
                }
                """.formatted(auditStatus), adminAccessToken)
                .andExpect(status().isOk());
    }

    private String taskJson(String title) {
        return """
                {
                  "title": "%s",
                  "description": "下午五点前从驿站取到宿舍楼下",
                  "category": "ERRAND",
                  "location": "校园驿站",
                  "reward": 6.50
                }
                """.formatted(title);
    }

    private ResultActions postJson(String path, String json, String accessToken) throws Exception {
        var request = post(path)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .content(json);
        if (accessToken != null) {
            request.header("Authorization", "Bearer " + accessToken);
        }
        return mockMvc.perform(request);
    }

    private JsonNode readData(ResultActions actions) throws Exception {
        MvcResult result = actions.andExpect(status().isOk()).andReturn();
        assertThat(result.getResponse().getStatus()).isBetween(200, 299);
        return objectMapper.readTree(result.getResponse().getContentAsString()).path("data");
    }

    private record UserSession(long userId, String accessToken) {
    }
}
