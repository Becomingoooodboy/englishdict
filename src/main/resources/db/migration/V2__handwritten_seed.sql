INSERT INTO dictionary_source (
    id, name, source_url, license_name, license_url, attribution, cache_policy
) VALUES (
    1, 'EnglishDict 自编示例', NULL, '自编内容', NULL, '开发阶段手写示例词条', '可在本项目中保存'
);

INSERT INTO import_batch (
    id, source_id, source_version, checksum, status
) VALUES (
    1, 1, 'seed-2026-11-11', 'manual-seed-v1', 'PUBLISHED'
);

INSERT INTO app_user (id, login_name, enabled)
VALUES (1, 'owner', TRUE);

INSERT INTO entry (
    id, headword, normalized_headword, language, entry_type, status, source_id, import_batch_id
) VALUES
    (1, 'bank', 'bank', 'en', 'WORD', 'ACTIVE', 1, 1),
    (2, 'run', 'run', 'en', 'WORD', 'ACTIVE', 1, 1),
    (3, 'light', 'light', 'en', 'WORD', 'ACTIVE', 1, 1),
    (4, 'clear', 'clear', 'en', 'WORD', 'ACTIVE', 1, 1),
    (5, 'charge', 'charge', 'en', 'WORD', 'ACTIVE', 1, 1),
    (6, 'take care', 'take care', 'en', 'PHRASE', 'ACTIVE', 1, 1);

INSERT INTO pronunciation (
    id, entry_id, accent, ipa, audio_url, audio_source_id, sort_order
) VALUES
    (1, 1, 'UK', '/bæŋk/', NULL, NULL, 1),
    (2, 1, 'US', '/bæŋk/', NULL, NULL, 2),
    (3, 2, 'UK', '/rʌn/', NULL, NULL, 1),
    (4, 2, 'US', '/rʌn/', NULL, NULL, 2),
    (5, 3, 'UK', '/laɪt/', NULL, NULL, 1),
    (6, 3, 'US', '/laɪt/', NULL, NULL, 2),
    (7, 4, 'UK', '/klɪə/', NULL, NULL, 1),
    (8, 4, 'US', '/klɪr/', NULL, NULL, 2),
    (9, 5, 'UK', '/tʃɑːdʒ/', NULL, NULL, 1),
    (10, 5, 'US', '/tʃɑːrdʒ/', NULL, NULL, 2);

INSERT INTO sense (
    id, entry_id, part_of_speech, sense_order, gloss_zh,
    definition_en, usage_label, source_id, source_ref
) VALUES
    (101, 1, 'noun', 1, '银行', 'An organization that keeps and lends money.', NULL, 1, NULL),
    (102, 1, 'noun', 2, '河岸；堤岸', 'The land beside a river.', NULL, 1, NULL),
    (103, 1, 'verb', 3, '把钱存入银行', 'To put money into a bank.', NULL, 1, NULL),
    (201, 2, 'verb', 1, '跑；奔跑', 'To move quickly on foot.', NULL, 1, NULL),
    (202, 2, 'verb', 2, '经营；管理', 'To manage an activity or business.', NULL, 1, NULL),
    (203, 2, 'noun', 3, '一次跑步', 'An occasion of running.', NULL, 1, NULL),
    (301, 3, 'noun', 1, '光；光线', 'Brightness that lets us see.', NULL, 1, NULL),
    (302, 3, 'adjective', 2, '轻的', 'Not heavy.', NULL, 1, NULL),
    (303, 3, 'verb', 3, '点燃；照亮', 'To make something start burning or shine.', NULL, 1, NULL),
    (401, 4, 'adjective', 1, '清楚的；明白的', 'Easy to understand.', NULL, 1, NULL),
    (402, 4, 'verb', 2, '清理；移走', 'To remove things from an area.', NULL, 1, NULL),
    (501, 5, 'verb', 1, '收费；索价', 'To ask someone to pay a price.', NULL, 1, NULL),
    (502, 5, 'noun', 2, '费用；收费', 'An amount of money asked for a service.', NULL, 1, NULL),
    (601, 6, 'phrase', 1, '保重；小心', 'Used to wish someone well or ask them to be careful.', NULL, 1, NULL);

INSERT INTO example (
    id, sense_id, sentence_en, translation_zh, translation_kind,
    source_id, source_ref, sort_order
) VALUES
    (1001, 101, 'I stopped at the bank before work.', '上班前我去了一趟银行。', 'HUMAN', 1, NULL, 1),
    (1002, 102, 'We sat on the bank and watched the river.', '我们坐在河岸上看河水。', 'HUMAN', 1, NULL, 1),
    (1003, 103, 'She banks her savings every month.', '她每个月都把积蓄存入银行。', 'HUMAN', 1, NULL, 1),
    (2001, 201, 'He runs in the park every morning.', '他每天早上在公园跑步。', 'HUMAN', 1, NULL, 1),
    (2002, 202, 'They run a small bookshop together.', '他们一起经营一家小书店。', 'HUMAN', 1, NULL, 1),
    (2003, 203, 'I went for a short run after lunch.', '午饭后我短跑了一会儿。', 'HUMAN', 1, NULL, 1),
    (3001, 301, 'The morning light filled the room.', '晨光照满了房间。', 'HUMAN', 1, NULL, 1),
    (3002, 302, 'This bag is light enough to carry.', '这个包很轻，拿得动。', 'HUMAN', 1, NULL, 1),
    (3003, 303, 'Please light the candle.', '请点燃蜡烛。', 'HUMAN', 1, NULL, 1),
    (4001, 401, 'Her explanation was clear and simple.', '她的解释清楚又简单。', 'HUMAN', 1, NULL, 1),
    (4002, 402, 'We need to clear the table.', '我们需要清理桌子。', 'HUMAN', 1, NULL, 1),
    (5001, 501, 'How much do you charge for delivery?', '送货你们收多少钱？', 'HUMAN', 1, NULL, 1),
    (5002, 502, 'There is no extra charge for this service.', '这项服务不另收费。', 'HUMAN', 1, NULL, 1),
    (6001, 601, 'Take care on your way home.', '回家的路上注意安全。', 'HUMAN', 1, NULL, 1);

INSERT INTO word_form (
    id, entry_id, form, normalized_form, form_type
) VALUES
    (1, 1, 'banks', 'banks', 'plural'),
    (2, 2, 'ran', 'ran', 'past'),
    (3, 2, 'running', 'running', 'present_participle'),
    (4, 3, 'lit', 'lit', 'past'),
    (5, 5, 'charges', 'charges', 'third_person');
