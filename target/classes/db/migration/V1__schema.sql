CREATE TABLE dictionary_source (
    id BIGINT PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    source_url VARCHAR(500),
    license_name VARCHAR(120) NOT NULL,
    license_url VARCHAR(500),
    attribution VARCHAR(500),
    cache_policy VARCHAR(120) NOT NULL
) COMMENT='词典内容来源与许可';

CREATE TABLE import_batch (
    id BIGINT PRIMARY KEY,
    source_id BIGINT NOT NULL,
    source_version VARCHAR(120) NOT NULL,
    checksum VARCHAR(128) NOT NULL,
    imported_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    status VARCHAR(20) NOT NULL,
    CONSTRAINT fk_batch_source FOREIGN KEY (source_id) REFERENCES dictionary_source(id),
    CONSTRAINT uk_batch_source_version UNIQUE (source_id, source_version)
) COMMENT='词典内容导入批次';

CREATE TABLE entry (
    id BIGINT PRIMARY KEY,
    headword VARCHAR(120) NOT NULL,
    normalized_headword VARCHAR(120) NOT NULL,
    language VARCHAR(12) NOT NULL DEFAULT 'en',
    entry_type VARCHAR(20) NOT NULL DEFAULT 'WORD',
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    source_id BIGINT NOT NULL,
    import_batch_id BIGINT NOT NULL,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_entry_source FOREIGN KEY (source_id) REFERENCES dictionary_source(id),
    CONSTRAINT fk_entry_batch FOREIGN KEY (import_batch_id) REFERENCES import_batch(id),
    CONSTRAINT uk_entry_headword UNIQUE (language, normalized_headword, entry_type)
) COMMENT='英文词条';

CREATE TABLE pronunciation (
    id BIGINT PRIMARY KEY,
    entry_id BIGINT NOT NULL,
    accent VARCHAR(4) NOT NULL,
    ipa VARCHAR(120),
    audio_url VARCHAR(500),
    audio_source_id BIGINT,
    sort_order INT NOT NULL,
    CONSTRAINT fk_pronunciation_entry FOREIGN KEY (entry_id) REFERENCES entry(id),
    CONSTRAINT fk_pronunciation_source FOREIGN KEY (audio_source_id) REFERENCES dictionary_source(id),
    CONSTRAINT uk_pronunciation_accent UNIQUE (entry_id, accent)
) COMMENT='词条英美读音';

CREATE TABLE sense (
    id BIGINT PRIMARY KEY,
    entry_id BIGINT NOT NULL,
    part_of_speech VARCHAR(30) NOT NULL,
    sense_order INT NOT NULL,
    gloss_zh VARCHAR(500) NOT NULL,
    definition_en VARCHAR(1000),
    usage_label VARCHAR(100),
    source_id BIGINT NOT NULL,
    source_ref VARCHAR(500),
    CONSTRAINT fk_sense_entry FOREIGN KEY (entry_id) REFERENCES entry(id),
    CONSTRAINT fk_sense_source FOREIGN KEY (source_id) REFERENCES dictionary_source(id),
    CONSTRAINT uk_sense_order UNIQUE (entry_id, sense_order)
) COMMENT='按词性和顺序拆分的义项';

CREATE TABLE example (
    id BIGINT PRIMARY KEY,
    sense_id BIGINT NOT NULL,
    sentence_en VARCHAR(1000) NOT NULL,
    translation_zh VARCHAR(1000),
    translation_kind VARCHAR(20) NOT NULL DEFAULT 'HUMAN',
    source_id BIGINT NOT NULL,
    source_ref VARCHAR(500),
    sort_order INT NOT NULL DEFAULT 1,
    CONSTRAINT fk_example_sense FOREIGN KEY (sense_id) REFERENCES sense(id),
    CONSTRAINT fk_example_source FOREIGN KEY (source_id) REFERENCES dictionary_source(id),
    CONSTRAINT uk_example_order UNIQUE (sense_id, sort_order)
) COMMENT='对应义项的英汉例句';

CREATE TABLE word_form (
    id BIGINT PRIMARY KEY,
    entry_id BIGINT NOT NULL,
    form VARCHAR(120) NOT NULL,
    normalized_form VARCHAR(120) NOT NULL,
    form_type VARCHAR(30) NOT NULL,
    CONSTRAINT fk_word_form_entry FOREIGN KEY (entry_id) REFERENCES entry(id),
    INDEX ix_word_form_normalized (normalized_form)
) COMMENT='英文词形到原形的映射';

CREATE TABLE app_user (
    id BIGINT PRIMARY KEY,
    login_name VARCHAR(80) NOT NULL UNIQUE,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) COMMENT='个人用户身份索引，凭证由服务端环境变量管理';

CREATE TABLE favorite (
    user_id BIGINT NOT NULL,
    entry_id BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (user_id, entry_id),
    CONSTRAINT fk_favorite_user FOREIGN KEY (user_id) REFERENCES app_user(id),
    CONSTRAINT fk_favorite_entry FOREIGN KEY (entry_id) REFERENCES entry(id)
) COMMENT='个人生词本';

CREATE TABLE lookup_history (
    user_id BIGINT NOT NULL,
    entry_id BIGINT NOT NULL,
    last_lookup_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    lookup_count INT NOT NULL DEFAULT 1,
    PRIMARY KEY (user_id, entry_id),
    CONSTRAINT fk_history_user FOREIGN KEY (user_id) REFERENCES app_user(id),
    CONSTRAINT fk_history_entry FOREIGN KEY (entry_id) REFERENCES entry(id)
) COMMENT='个人最近查词记录';
