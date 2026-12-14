CREATE TABLE IF NOT EXISTS entry_source_metadata (
    entry_id BIGINT NOT NULL,
    source_id BIGINT NOT NULL,
    import_batch_id BIGINT NOT NULL,
    pos_data VARCHAR(200),
    collins_rank INT,
    oxford_core BOOLEAN,
    tags VARCHAR(500),
    bnc_rank INT,
    frq_rank INT,
    detail_text TEXT,
    PRIMARY KEY (entry_id, source_id),
    CONSTRAINT fk_source_metadata_entry FOREIGN KEY (entry_id) REFERENCES entry(id),
    CONSTRAINT fk_source_metadata_source FOREIGN KEY (source_id) REFERENCES dictionary_source(id),
    CONSTRAINT fk_source_metadata_batch FOREIGN KEY (import_batch_id) REFERENCES import_batch(id)
) COMMENT='外部词库的来源专属词频、标签与原始扩展数据';