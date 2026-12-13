package com.zhixue.dto.kb;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 知识库批量导入请求（对齐知识库种子包 v0.1 数据格式）。
 *
 * <p>支持三类数据：知识点树 / 知识片段(RAG 语料) / 题目，均可选、可任意组合，
 * 便于知识库同学交付「完整版」数据后直接导入，无需改 seed.sql。</p>
 *
 * <p>字段名沿用种子包的 snake_case，用 {@link JsonProperty} 映射，
 * 知识库同学可直接把 knowledge_points.json / chunks.jsonl / questions.json 的内容
 * 拼成一次请求提交。</p>
 */
@Data
public class KbImportRequest {

    /** 本次导入的知识库版本（如 0.2.0）；不传则回退到配置 zhixue.kb.version */
    @JsonProperty("kb_version")
    private String kbVersion;

    @JsonProperty("knowledge_points")
    private List<KnowledgePoint> knowledgePoints;

    private List<Chunk> chunks;

    private List<Question> questions;

    // ---------- 知识点（knowledge_points.json） ----------

    @Data
    public static class KnowledgePoint {
        @JsonProperty("kp_id")
        private String kpId;

        private String title;

        /** 1 模块 / 2 分组 / 3 叶子 */
        private Integer level;

        @JsonProperty("parent_id")
        private String parentId;

        /** 同级排序，映射到表 sort_order */
        private Integer order;

        private String summary;

        private List<String> keywords;

        private Integer difficulty;
    }

    // ---------- 知识片段（chunks.jsonl） ----------

    @Data
    public static class Chunk {
        @JsonProperty("chunk_id")
        private String chunkId;

        /** 片段自身版本（若为空则用请求级 kb_version） */
        @JsonProperty("kb_version")
        private String kbVersion;

        /** 归属叶子知识点编号 */
        @JsonProperty("kp_ids")
        private List<String> kpIds;

        private String title;

        /** concept/syntax/code/output/mistake/faq/best-practice */
        private String type;

        private Integer difficulty;

        private String text;

        private Code code;

        private Source source;

        private List<String> keywords;

        @JsonProperty("min_jdk")
        private Integer minJdk;

        /** 更新日期，如 2026-11-21 */
        @JsonProperty("updated_at")
        private String updatedAt;
    }

    @Data
    public static class Code {
        private String language;

        private String code;

        @JsonProperty("expected_output")
        private String expectedOutput;
    }

    @Data
    public static class Source {
        private String id;
        private String title;
        private String url;
        private String locator;
        private String license;
    }

    // ---------- 题目（questions.json） ----------

    @Data
    public static class Question {
        @JsonProperty("question_id")
        private String questionId;

        @JsonProperty("kp_ids")
        private List<String> kpIds;

        /** single/multiple/judge/fill/code-reading/code-completion */
        private String type;

        private Integer difficulty;

        private String stem;

        /** code-* 类型题目的代码 */
        private String code;

        /** 选项 [{key,text}] */
        private List<Map<String, Object>> options;

        /** 答案数组，如 ["B"] / ["A","C"] */
        private List<String> answer;

        private String explanation;

        /** 易错提示 {"A":"..."} */
        @JsonProperty("common_wrong")
        private Map<String, Object> commonWrong;

        /** 依据的知识片段 */
        @JsonProperty("source_chunk_ids")
        private List<String> sourceChunkIds;

        private Integer score;

        private List<String> tags;
    }
}
