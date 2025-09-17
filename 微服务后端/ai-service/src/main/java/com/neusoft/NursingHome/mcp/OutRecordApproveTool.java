package com.neusoft.NursingHome.mcp;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.neusoft.NursingHome.po.OutRecord;
import com.neusoft.NursingHome.service.OutRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.text.SimpleDateFormat;
import java.util.List;

@Component
public class OutRecordApproveTool implements CustomToolExecutor {
    @Autowired
    private OutRecordService outRecordService;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    @Override
    public String getToolName() {
        return "auto_waichu_approve";
    }

    @Override
    public String getToolDescription() {
        return "自动外出审批，AI分析每条外出记录是否建议通过，并给出理由";
    }

    @Override
    public String getSchema() {
        return "{}"; // 无需参数
    }

    @Override
    public String execute(String input) {
        try {
            // 查询所有待审批外出记录（status=0）
            List<OutRecord> records = outRecordService.pageOutRecordsByStatus(1L, 1000L, 0, null).getData();
            ArrayNode result = objectMapper.createArrayNode();
            for (OutRecord r : records) {
                ObjectNode item = objectMapper.createObjectNode();
                item.put("outId", r.getOutId());
                item.put("name", r.getName());
                item.put("customerId", r.getCustomerId());
                item.put("userId", r.getUserId());
                item.put("outTime", r.getOutTime() == null ? null : sdf.format(r.getOutTime()));
                item.put("planTime", r.getPlanTime() == null ? null : sdf.format(r.getPlanTime()));
                item.put("people", r.getPeople());
                item.put("relationship", r.getRelationship());
                item.put("outReason", r.getOutReason());
                item.put("tel", r.getTel());
                item.put("status", r.getStatus());
                // 这里不做AI判断，交给大模型分析
                result.add(item);
            }
            return objectMapper.writeValueAsString(result);
        } catch (Exception e) {
            return "[]";
        }
    }
} 