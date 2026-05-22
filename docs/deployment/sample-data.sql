-- Sample Data for Drama Interactive Platform
-- Run this script after database schema is created

-- ============================================
-- Series Data
-- ============================================

INSERT INTO series (id, title, description, cover_url, status, created_at, updated_at) VALUES
(1, '甜蜜爱情剧',
 '一段甜蜜动人的爱情故事，讲述两个年轻人从相遇到相知的美好过程。在这部短剧中，您可以通过选择不同的剧情分支，体验不同的爱情走向。',
 'https://cdn.drama-app.com/covers/series-1.jpg',
 'PUBLISHED',
 NOW(),
 NOW());

INSERT INTO series (id, title, description, cover_url, status, created_at, updated_at) VALUES
(2, '都市职场剧',
 '讲述年轻人在都市职场中的奋斗故事。面对工作中的各种挑战，您的每一个选择都会影响主角的职业生涯发展。',
 'https://cdn.drama-app.com/covers/series-2.jpg',
 'PUBLISHED',
 NOW(),
 NOW());

-- ============================================
-- Videos Data (Episodes)
-- ============================================

INSERT INTO videos (id, series_id, episode_number, title, description, video_url, duration, thumbnail_url, status, created_at, updated_at) VALUES
(1, 1, 1, '第1集：初遇',
 '男女主角在一次偶然的机会下相遇，命运的齿轮开始转动...',
 'https://cdn.drama-app.com/videos/series-1/episode-1.mp4',
 180, -- 3 minutes
 'https://cdn.drama-app.com/thumbnails/series-1/episode-1.jpg',
 'PUBLISHED',
 NOW(),
 NOW());

INSERT INTO videos (id, series_id, episode_number, title, description, video_url, duration, thumbnail_url, status, created_at, updated_at) VALUES
(2, 1, 2, '第2集：心动',
 '相处中，两人逐渐对彼此产生了好感，但谁都不敢迈出第一步...',
 'https://cdn.drama-app.com/videos/series-1/episode-2.mp4',
 240, -- 4 minutes
 'https://cdn.drama-app.com/thumbnails/series-1/episode-2.jpg',
 'PUBLISHED',
 NOW(),
 NOW());

INSERT INTO videos (id, series_id, episode_number, title, description, video_url, duration, thumbnail_url, status, created_at, updated_at) VALUES
(3, 1, 3, '第3集：告白',
 '终于，鼓起勇气向对方表达心意，爱情的花朵开始绽放...',
 'https://cdn.drama-app.com/videos/series-1/episode-3.mp4',
 300, -- 5 minutes
 'https://cdn.drama-app.com/thumbnails/series-1/episode-3.jpg',
 'PUBLISHED',
 NOW(),
 NOW());

-- ============================================
-- Highlights Data
-- ============================================

-- Episode 1 Highlights
INSERT INTO highlights (id, video_id, timestamp, type, title, description, interaction_prompt, created_at, updated_at) VALUES
(1, 1, 30, 'conflict', '意外碰撞',
 '两人在转角处相撞，咖啡洒了一地',
 '这个意外是命中注定还是纯属巧合？',
 NOW(),
 NOW());

INSERT INTO highlights (id, video_id, timestamp, type, title, description, interaction_prompt, created_at, updated_at) VALUES
(2, 1, 60, 'sweet', '温柔相助',
 '男主主动帮忙收拾，展现绅士风度',
 '点击为他点赞！',
 NOW(),
 NOW());

INSERT INTO highlights (id, video_id, timestamp, type, title, description, interaction_prompt, created_at, updated_at) VALUES
(3, 1, 90, 'reversal', '身份揭晓',
 '原来她就是新来的同事',
 '这个反转如何？',
 NOW(),
 NOW());

-- Episode 2 Highlights
INSERT INTO highlights (id, video_id, timestamp, type, title, description, interaction_prompt, created_at, updated_at) VALUES
(4, 2, 45, 'sweet', '共进午餐',
 '两人第一次一起吃饭，气氛温馨',
 '他们的互动甜蜜吗？',
 NOW(),
 NOW());

INSERT INTO highlights (id, video_id, timestamp, type, title, description, interaction_prompt, created_at, updated_at) VALUES
(5, 2, 90, 'conflict', '误会产生',
 '看到男主和另一个女生说话，女主心生误会',
 '这个误会如何化解？',
 NOW(),
 NOW());

INSERT INTO highlights (id, video_id, timestamp, type, title, description, interaction_prompt, created_at, updated_at) VALUES
(6, 2, 120, 'reversal', '真相大白',
 '原来那个女生是男主的表妹',
 '这个反转意外吗？',
 NOW(),
 NOW());

INSERT INTO highlights (id, video_id, timestamp, type, title, description, interaction_prompt, created_at, updated_at) VALUES
(7, 2, 180, 'sweet', '牵手时刻',
 '误会消除后，两人的关系更进一步',
 '这个瞬间心动了吗？',
 NOW(),
 NOW());

-- Episode 3 Highlights
INSERT INTO highlights (id, video_id, timestamp, type, title, description, interaction_prompt, created_at, updated_at) VALUES
(8, 3, 60, 'conflict', '表白前的紧张',
 '男主准备表白，内心无比紧张',
 '他能成功吗？',
 NOW(),
 NOW());

INSERT INTO highlights (id, video_id, timestamp, type, title, description, interaction_prompt, created_at, updated_at) VALUES
(9, 3, 120, 'sweet', '浪漫告白',
 '男主鼓起勇气，在星空下说出心里话',
 '这一刻太甜了！',
 NOW(),
 NOW());

INSERT INTO highlights (id, video_id, timestamp, type, title, description, interaction_prompt, created_at, updated_at) VALUES
(10, 3, 240, 'reversal', '惊喜结局',
 '女主从身后拿出早已准备好的礼物',
 '原来她也在等待这一天！',
 NOW(),
 NOW());

-- ============================================
-- Branches Data
-- ============================================

-- Episode 2 Branch (at 150 seconds)
INSERT INTO branches (id, video_id, timestamp, type, title, description, options, created_at, updated_at) VALUES
(1, 2, 150, 'preset', '晚餐之约',
 '男主想邀请女主共进晚餐，但不知道该怎么开口',
 '["直接邀请：下班后一起吃饭吧？", "委婉询问：你知道附近有什么好吃的吗？", "制造巧合：我也正好想去那家店"]',
 NOW(),
 NOW());

-- Episode 3 Branch (at 180 seconds)
INSERT INTO branches (id, video_id, timestamp, type, title, description, options, created_at, updated_at) VALUES
(2, 3, 180, 'ai_generated', '表白地点',
 '男主在思考最佳的表白地点，让AI帮您选择一个浪漫的场景',
 '["公司楼顶的星空下", "初次相遇的咖啡店", "江边的灯火阑珊处"]',
 NOW(),
 NOW());

-- ============================================
-- User Interaction Samples (Optional)
-- ============================================

-- These can be uncommented to test user data
-- INSERT INTO user_interactions (id, user_id, highlight_id, interaction_type, reaction, created_at) VALUES
-- (1, 'user-001', 1, 'REACTION', 'surprise', NOW()),
-- (2, 'user-001', 2, 'REACTION', 'love', NOW()),
-- (3, 'user-002', 1, 'REACTION', 'like', NOW());

-- ============================================
-- Branch Selection Samples (Optional)
-- ============================================

-- INSERT INTO branch_selections (id, branch_id, selected_option, user_id, created_at) VALUES
-- (1, 1, 0, 'user-001', NOW()),
-- (2, 1, 1, 'user-002', NOW()),
-- (3, 2, 2, 'user-001', NOW());

-- ============================================
-- AI Generated Content Samples (Optional)
-- ============================================

-- INSERT INTO ai_contents (id, branch_id, prompt, generated_content, model_used, created_at) VALUES
-- (1, 2, '请生成一段浪漫的表白场景描述',
--  '月光如水，倾洒在江面上。远处的灯火映照着两人的身影。他轻轻握住她的手，声音微微颤抖："其实，我有很多话想对你说..."',
--  'claude-sonnet-4-20250514',
--  NOW());

-- ============================================
-- Verify Data
-- ============================================

-- Run these queries to verify data insertion
-- SELECT COUNT(*) as series_count FROM series;
-- SELECT COUNT(*) as videos_count FROM videos;
-- SELECT COUNT(*) as highlights_count FROM highlights;
-- SELECT COUNT(*) as branches_count FROM branches;

-- Sample queries for testing
-- Get all videos for series 1
-- SELECT v.*, s.title as series_title FROM videos v
-- JOIN series s ON v.series_id = s.id
-- WHERE s.id = 1 ORDER BY v.episode_number;

-- Get all highlights for video 1
-- SELECT h.* FROM highlights h WHERE h.video_id = 1 ORDER BY h.timestamp;

-- Get all branches for video 2
-- SELECT b.* FROM branches b WHERE b.video_id = 2;
