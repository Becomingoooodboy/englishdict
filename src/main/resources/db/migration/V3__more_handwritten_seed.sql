INSERT INTO import_batch (
    id, source_id, source_version, checksum, status
) VALUES (
    2, 1, 'seed-2026-11-11-expanded', 'manual-seed-v2', 'PUBLISHED'
);

INSERT INTO entry (
    id, headword, normalized_headword, language, entry_type, status, source_id, import_batch_id
) VALUES
    (7, 'apple', 'apple', 'en', 'WORD', 'ACTIVE', 1, 1),
    (8, 'book', 'book', 'en', 'WORD', 'ACTIVE', 1, 1),
    (9, 'learn', 'learn', 'en', 'WORD', 'ACTIVE', 1, 1),
    (10, 'study', 'study', 'en', 'WORD', 'ACTIVE', 1, 1),
    (11, 'practice', 'practice', 'en', 'WORD', 'ACTIVE', 1, 1),
    (12, 'example', 'example', 'en', 'WORD', 'ACTIVE', 1, 1),
    (13, 'sentence', 'sentence', 'en', 'WORD', 'ACTIVE', 1, 1),
    (14, 'word', 'word', 'en', 'WORD', 'ACTIVE', 1, 1),
    (15, 'meaning', 'meaning', 'en', 'WORD', 'ACTIVE', 1, 1),
    (16, 'sound', 'sound', 'en', 'WORD', 'ACTIVE', 1, 1),
    (17, 'listen', 'listen', 'en', 'WORD', 'ACTIVE', 1, 1),
    (18, 'speak', 'speak', 'en', 'WORD', 'ACTIVE', 1, 1),
    (19, 'read', 'read', 'en', 'WORD', 'ACTIVE', 1, 1),
    (20, 'write', 'write', 'en', 'WORD', 'ACTIVE', 1, 1),
    (21, 'think', 'think', 'en', 'WORD', 'ACTIVE', 1, 1),
    (22, 'know', 'know', 'en', 'WORD', 'ACTIVE', 1, 1),
    (23, 'work', 'work', 'en', 'WORD', 'ACTIVE', 1, 1),
    (24, 'time', 'time', 'en', 'WORD', 'ACTIVE', 1, 1),
    (25, 'day', 'day', 'en', 'WORD', 'ACTIVE', 1, 1),
    (26, 'home', 'home', 'en', 'WORD', 'ACTIVE', 1, 1),
    (27, 'friend', 'friend', 'en', 'WORD', 'ACTIVE', 1, 1),
    (28, 'water', 'water', 'en', 'WORD', 'ACTIVE', 1, 1),
    (29, 'build', 'build', 'en', 'WORD', 'ACTIVE', 1, 1),
    (30, 'change', 'change', 'en', 'WORD', 'ACTIVE', 1, 1);

UPDATE entry
SET import_batch_id = 2
WHERE id BETWEEN 7 AND 30;

INSERT INTO sense (
    id, entry_id, part_of_speech, sense_order, gloss_zh,
    definition_en, usage_label, source_id, source_ref
) VALUES
    (701, 7, 'noun', 1, '苹果', 'A round fruit with firm flesh.', NULL, 1, NULL),
    (801, 8, 'noun', 1, '书', 'A set of written pages bound together.', NULL, 1, NULL),
    (901, 9, 'verb', 1, '学习；学会', 'To gain knowledge or a skill.', NULL, 1, NULL),
    (1001, 10, 'verb', 1, '学习；研究', 'To spend time learning about a subject.', NULL, 1, NULL),
    (1101, 11, 'noun', 1, '练习', 'Repeated activity to improve a skill.', NULL, 1, NULL),
    (1201, 12, 'noun', 1, '例子；实例', 'Something that shows what a group or idea is like.', NULL, 1, NULL),
    (1301, 13, 'noun', 1, '句子', 'A group of words expressing a complete thought.', NULL, 1, NULL),
    (1401, 14, 'noun', 1, '单词；词语', 'A unit of language with meaning.', NULL, 1, NULL),
    (1501, 15, 'noun', 1, '意思；含义', 'The idea expressed by a word or action.', NULL, 1, NULL),
    (1601, 16, 'noun', 1, '声音', 'Something that can be heard.', NULL, 1, NULL),
    (1701, 17, 'verb', 1, '听；倾听', 'To pay attention to a sound.', NULL, 1, NULL),
    (1801, 18, 'verb', 1, '说话；讲', 'To use your voice to say words.', NULL, 1, NULL),
    (1901, 19, 'verb', 1, '阅读；读', 'To look at and understand written words.', NULL, 1, NULL),
    (2001, 20, 'verb', 1, '写；书写', 'To form words on a surface.', NULL, 1, NULL),
    (2101, 21, 'verb', 1, '思考；想', 'To use your mind to consider something.', NULL, 1, NULL),
    (2201, 22, 'verb', 1, '知道；了解', 'To have information in your mind.', NULL, 1, NULL),
    (2301, 23, 'noun', 1, '工作', 'An activity done as part of a job.', NULL, 1, NULL),
    (2401, 24, 'noun', 1, '时间', 'The ongoing sequence of events.', NULL, 1, NULL),
    (2501, 25, 'noun', 1, '一天；白天', 'A period of twenty-four hours.', NULL, 1, NULL),
    (2601, 26, 'noun', 1, '家', 'The place where someone lives.', NULL, 1, NULL),
    (2701, 27, 'noun', 1, '朋友', 'A person you know and like.', NULL, 1, NULL),
    (2801, 28, 'noun', 1, '水', 'A clear liquid needed by living things.', NULL, 1, NULL),
    (2901, 29, 'verb', 1, '建造；建立', 'To make something by joining parts.', NULL, 1, NULL),
    (3001, 30, 'verb', 1, '改变；变化', 'To make or become different.', NULL, 1, NULL);

INSERT INTO example (
    id, sense_id, sentence_en, translation_zh, translation_kind,
    source_id, source_ref, sort_order
) VALUES
    (7001, 701, 'She put an apple in her bag.', '她把一个苹果放进包里。', 'HUMAN', 1, NULL, 1),
    (8001, 801, 'This book is easy to read.', '这本书读起来很容易。', 'HUMAN', 1, NULL, 1),
    (9001, 901, 'I want to learn a new language.', '我想学一门新语言。', 'HUMAN', 1, NULL, 1),
    (10001, 1001, 'We study together on weekends.', '我们周末一起学习。', 'HUMAN', 1, NULL, 1),
    (11001, 1101, 'A little practice every day helps.', '每天练习一点会有帮助。', 'HUMAN', 1, NULL, 1),
    (12001, 1201, 'Can you give me an example?', '你能给我举个例子吗？', 'HUMAN', 1, NULL, 1),
    (13001, 1301, 'Please write one short sentence.', '请写一个短句。', 'HUMAN', 1, NULL, 1),
    (14001, 1401, 'I looked up the word again.', '我又查了一遍这个单词。', 'HUMAN', 1, NULL, 1),
    (15001, 1501, 'I understand the meaning now.', '我现在明白这个意思了。', 'HUMAN', 1, NULL, 1),
    (16001, 1601, 'I heard a sound outside.', '我听见外面有声音。', 'HUMAN', 1, NULL, 1),
    (17001, 1701, 'Listen to the word and repeat it.', '听这个词，然后跟读。', 'HUMAN', 1, NULL, 1),
    (18001, 1801, 'Please speak a little more slowly.', '请说得再慢一点。', 'HUMAN', 1, NULL, 1),
    (19001, 1901, 'I read a few pages before bed.', '睡前我读了几页书。', 'HUMAN', 1, NULL, 1),
    (20001, 2001, 'Write your answer below.', '把你的答案写在下面。', 'HUMAN', 1, NULL, 1),
    (21001, 2101, 'Let me think about that.', '让我想一想。', 'HUMAN', 1, NULL, 1),
    (22001, 2201, 'Do you know this word?', '你认识这个单词吗？', 'HUMAN', 1, NULL, 1),
    (23001, 2301, 'She starts work at nine.', '她九点开始工作。', 'HUMAN', 1, NULL, 1),
    (24001, 2401, 'We still have enough time.', '我们还有足够的时间。', 'HUMAN', 1, NULL, 1),
    (25001, 2501, 'It was a warm day.', '那是温暖的一天。', 'HUMAN', 1, NULL, 1),
    (26001, 2601, 'I stayed at home this evening.', '今晚我待在家里。', 'HUMAN', 1, NULL, 1),
    (27001, 2701, 'My friend called me yesterday.', '我朋友昨天给我打了电话。', 'HUMAN', 1, NULL, 1),
    (28001, 2801, 'Please drink some water.', '请喝点水。', 'HUMAN', 1, NULL, 1),
    (29001, 2901, 'They plan to build a small bridge.', '他们计划建一座小桥。', 'HUMAN', 1, NULL, 1),
    (30001, 3001, 'Plans can change over time.', '计划会随着时间改变。', 'HUMAN', 1, NULL, 1);
