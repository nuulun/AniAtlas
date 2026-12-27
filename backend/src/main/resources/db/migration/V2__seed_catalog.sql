-- Reference Genres
INSERT INTO genre (name, slug) VALUES
    ('Horror',        'horror'),
    ('Comedy',        'comedy'),
    ('Sci-Fi',        'sci-fi'),
    ('Fantasy',       'fantasy'),
    ('Drama',         'drama'),
    ('Musical',       'musical'),
    ('Mystery',       'mystery'),
    ('Slice of Life', 'slice-of-life'),
    ('Action',        'action'),
    ('Surreal',       'surreal');

-- Reference Tags
INSERT INTO tag (name, slug) VALUES
    ('2D',            '2d'),
    ('3D',            '3d'),
    ('hand-drawn',    'hand-drawn'),
    ('dark comedy',   'dark-comedy'),
    ('analog horror', 'analog-horror'),
    ('robots',        'robots'),
    ('cyberpunk',     'cyberpunk'),
    ('surreal',       'surreal'),
    ('no dialogue',   'no-dialogue'),
    ('pilot',         'pilot'),
    ('adventure',     'adventure'),
    ('psychological', 'psychological'),
    ('family',        'family'),
    ('supernatural',  'supernatural'),
    ('open movie',    'open-movie'),
    ('indie studio',  'indie-studio'),
    ('grease pencil', 'grease-pencil'),
    ('period piece',  'period-piece');

-- Real Independent Animation Creators & Studios
INSERT INTO author (name, youtube_channel_id) VALUES
    ('GLITCH',                  'UCn_FAXem2-e3HQvmK-mOH4g'),
    ('Lackadaisy',              'UCHORWLED2WrNcuLbfeRi2rA'),
    ('Vivziepop',               'UCzfyYDKyQxzgbaJnMj1FHrA'),
    ('Blender Studio',          'UCSMOQeBJ2RAnuFungnQOxLg'),
    ('Felix Colgrave',          'UCO7fujFV_MuxTM0TuZrnE6Q'),
    ('In a Heartbeat Film',     'UCW72F5wL3jZ5kV2uR7x9m8A'),
    ('Gooseworx',               'UCqVPimjVMOCVDpgW3iBoTOg');

-- Real Independent Animated Titles on YouTube (official embeddable video IDs)
INSERT INTO title (name, description, poster_url, format, status, release_year, source_type, source_playlist_id, source_video_id, moderation_status, submitted_as_author, avg_rating, rating_count) VALUES
    ('The Amazing Digital Circus',
     'A woman gets trapped in a crazy virtual world along with five other humans and is subjected to wacky games and personal trauma at the whims of a chaotic AI ringmaster.',
     'https://i.ytimg.com/vi/HwAPLk_sQ3w/hqdefault.jpg',
     'SERIES', 'ONGOING', 2023, 'PLAYLIST', 'PLHovnlOmsNLiM3hiw_oR20-i6w_V4yW-1', NULL, 'APPROVED', TRUE, 9.20, 48),

    ('Murder Drones',
     'On a frozen exoplanet after humanity wipes itself out, rebellious worker drone Uzi forms an unlikely alliance with a cheerful disassembly drone to uncover corporate secrets.',
     'https://i.ytimg.com/vi/mImFz8mkaHo/hqdefault.jpg',
     'SERIES', 'COMPLETED', 2021, 'PLAYLIST', 'PLHovnlOmsNLjyd32_9t_pM9b8S_8_0b01', NULL, 'APPROVED', TRUE, 8.95, 41),

    ('Lackadaisy',
     'Prohibition-era 1927 St. Louis: a struggling speakeasy staffed by jazz-loving anthropomorphic cats fights to survive rival bootleggers and crooked lawmen.',
     'https://i.ytimg.com/vi/vffu6FG4YP4/hqdefault.jpg',
     'SERIES', 'ONGOING', 2023, 'VIDEO', NULL, 'vffu6FG4YP4', 'APPROVED', TRUE, 9.10, 34),

    ('Hazbin Hotel (YouTube Pilot)',
     'The princess of Hell opens a rehabilitation hotel to peacefully reduce overpopulation in her kingdom, recruiting eccentric patrons and a mysterious Radio Demon.',
     'https://i.ytimg.com/vi/Zlmswo0S0e0/hqdefault.jpg',
     'SHORT', 'COMPLETED', 2019, 'VIDEO', NULL, 'Zlmswo0S0e0', 'APPROVED', TRUE, 8.60, 52),

    ('Helluva Boss',
     'Follows the misadventures of I.M.P (Immediate Murder Professionals), an imp-run assassination startup operating out of Hell with a stolen demonic grimoire.',
     'https://i.ytimg.com/vi/OlahNrlcgS4/hqdefault.jpg',
     'SERIES', 'ONGOING', 2019, 'PLAYLIST', 'PL-uopgYBi65HwiiDR9Y23lomAkGr9mm-S', NULL, 'APPROVED', TRUE, 8.75, 44),

    ('Double King',
     'A surreal, dialogue-free hand-drawn tale of a grotesque little monarch obsessively murdering rival kings to stack their crowns higher on his head.',
     'https://i.ytimg.com/vi/w_MSFkZHNi4/hqdefault.jpg',
     'SHORT', 'COMPLETED', 2017, 'VIDEO', NULL, 'w_MSFkZHNi4', 'APPROVED', TRUE, 9.05, 29),

    ('The Elephants Garden',
     'An ecological dreamscape rendered in vibrant hand-drawn 2D animation where strange creatures inhabit a living mechanical-botanical biosphere.',
     'https://i.ytimg.com/vi/vlUR09yRHZU/hqdefault.jpg',
     'SHORT', 'COMPLETED', 2013, 'VIDEO', NULL, 'vlUR09yRHZU', 'APPROVED', TRUE, 8.40, 18),

    ('In a Heartbeat',
     'A closeted boy runs the risk of being outed by his own heart after it literally pops out of his chest to chase down the boy of his dreams.',
     'https://i.ytimg.com/vi/2REkk9SCRn0/hqdefault.jpg',
     'SHORT', 'COMPLETED', 2017, 'VIDEO', NULL, '2REkk9SCRn0', 'APPROVED', FALSE, 8.85, 31),

    ('Sprite Fright',
     'When a rowdy group of 1980s teenagers trek into an isolated forest, they discover peaceful mushroom creatures that turn out to be a deadly force of nature.',
     'https://i.ytimg.com/vi/_cMxraX_5RE/hqdefault.jpg',
     'SHORT', 'COMPLETED', 2021, 'VIDEO', NULL, '_cMxraX_5RE', 'APPROVED', TRUE, 8.50, 22),

    ('Charge',
     'An impoverished older man breaks into an automated battery factory in a gritty cyberpunk future, triggering a desperate confrontation with a lethal security droid.',
     'https://i.ytimg.com/vi/UXqq0ZvbOnk/hqdefault.jpg',
     'SHORT', 'COMPLETED', 2022, 'VIDEO', NULL, 'UXqq0ZvbOnk', 'APPROVED', TRUE, 8.35, 19),

    ('Spring',
     'A poetic animated fantasy short following a shepherd girl and her loyal dog who confront ancient spirits to bring back the changing of the seasons.',
     'https://i.ytimg.com/vi/WhWc3b3KhnY/hqdefault.jpg',
     'SHORT', 'COMPLETED', 2019, 'VIDEO', NULL, 'WhWc3b3KhnY', 'APPROVED', TRUE, 8.70, 27),

    ('Sintel',
     'A lonely young woman travels across unforgiving lands searching for a baby dragon she befriended and named Scales, leading to a heartbreaking revelation.',
     'https://i.ytimg.com/vi/eRsGyueVLvQ/hqdefault.jpg',
     'SHORT', 'COMPLETED', 2010, 'VIDEO', NULL, 'eRsGyueVLvQ', 'APPROVED', TRUE, 8.90, 36),

    ('Cosmos Laundromat',
     'On a desolate island, a suicidal sheep named Franck meets a quirky salesman who offers him the gift of a lifetime—one minute in any other world.',
     'https://i.ytimg.com/vi/Y-rmzh0PI3c/hqdefault.jpg',
     'SHORT', 'COMPLETED', 2015, 'VIDEO', NULL, 'Y-rmzh0PI3c', 'APPROVED', TRUE, 8.55, 21),

    ('Big Buck Bunny',
     'A gentle giant rabbit wakes up to a peaceful spring morning until three mischievous rodents push his patience past the breaking point.',
     'https://i.ytimg.com/vi/aqz-KE-bpKQ/hqdefault.jpg',
     'SHORT', 'COMPLETED', 2008, 'VIDEO', NULL, 'aqz-KE-bpKQ', 'APPROVED', TRUE, 7.90, 25),

    ('Caminandes: Llamigos',
     'Koro the llama tries to grab delicious berries across an icy Patagonian valley while competing with an equally determined penguin.',
     'https://i.ytimg.com/vi/SkVqJ1SGeL0/hqdefault.jpg',
     'SHORT', 'COMPLETED', 2016, 'VIDEO', NULL, 'SkVqJ1SGeL0', 'APPROVED', TRUE, 7.80, 14),

    ('Wing It!',
     'A determined cat builds a makeshift rocket ship out of scrap while her enthusiastic dog partner accidentally pushes launch day ahead of schedule.',
     'https://i.ytimg.com/vi/u9lj-c29dxI/hqdefault.jpg',
     'SHORT', 'COMPLETED', 2023, 'VIDEO', NULL, 'u9lj-c29dxI', 'APPROVED', TRUE, 8.15, 16),

    ('Coffee Run',
     'Fueled by caffeine, a young woman sprints through vivid memories of her past in a painterly, rhythmic dialogue-free animation.',
     'https://i.ytimg.com/vi/PVGeM40dABA/hqdefault.jpg',
     'SHORT', 'COMPLETED', 2020, 'VIDEO', NULL, 'PVGeM40dABA', 'APPROVED', TRUE, 8.25, 15),

    ('Hero (Grease Pencil Short)',
     'A fast-paced 2D-in-3D adventure short crafted with Blender Grease Pencil, following a treasure hunter chased by rival explorers in an ancient temple.',
     'https://i.ytimg.com/vi/pKmSdY56VtY/hqdefault.jpg',
     'SHORT', 'COMPLETED', 2018, 'VIDEO', NULL, 'pKmSdY56VtY', 'APPROVED', TRUE, 8.05, 13);

-- Seasons (1 per seeded title)
INSERT INTO season (title_id, number, name, source_playlist_id)
SELECT id, 1, 'Season 1', source_playlist_id FROM title;

-- Episodes (verified public YouTube IDs)
INSERT INTO episode (season_id, number, name, youtube_video_id, duration_sec, available, embeddable, thumbnail_url, published_at)
VALUES
    ((SELECT s.id FROM season s JOIN title t ON t.id = s.title_id WHERE t.name = 'The Amazing Digital Circus'),
     1, 'PILOT', 'HwAPLk_sQ3w', 1524, TRUE, TRUE, 'https://i.ytimg.com/vi/HwAPLk_sQ3w/hqdefault.jpg', '2023-10-13'),

    ((SELECT s.id FROM season s JOIN title t ON t.id = s.title_id WHERE t.name = 'Murder Drones'),
     1, 'Episode 1: PILOT', 'mImFz8mkaHo', 1629, TRUE, TRUE, 'https://i.ytimg.com/vi/mImFz8mkaHo/hqdefault.jpg', '2021-10-29'),

    ((SELECT s.id FROM season s JOIN title t ON t.id = s.title_id WHERE t.name = 'Lackadaisy'),
     1, 'Lackadaisy (Pilot)', 'vffu6FG4YP4', 1618, TRUE, TRUE, 'https://i.ytimg.com/vi/vffu6FG4YP4/hqdefault.jpg', '2023-03-29'),

    ((SELECT s.id FROM season s JOIN title t ON t.id = s.title_id WHERE t.name = 'Hazbin Hotel (YouTube Pilot)'),
     1, 'PILOT', 'Zlmswo0S0e0', 1894, TRUE, TRUE, 'https://i.ytimg.com/vi/Zlmswo0S0e0/hqdefault.jpg', '2019-10-28'),

    ((SELECT s.id FROM season s JOIN title t ON t.id = s.title_id WHERE t.name = 'Helluva Boss'),
     1, 'PILOT', 'OlahNrlcgS4', 693, TRUE, TRUE, 'https://i.ytimg.com/vi/OlahNrlcgS4/hqdefault.jpg', '2019-11-25'),

    ((SELECT s.id FROM season s JOIN title t ON t.id = s.title_id WHERE t.name = 'Double King'),
     1, 'Double King', 'w_MSFkZHNi4', 580, TRUE, TRUE, 'https://i.ytimg.com/vi/w_MSFkZHNi4/hqdefault.jpg', '2017-05-10'),

    ((SELECT s.id FROM season s JOIN title t ON t.id = s.title_id WHERE t.name = 'The Elephants Garden'),
     1, 'The Elephants Garden', 'vlUR09yRHZU', 360, TRUE, TRUE, 'https://i.ytimg.com/vi/vlUR09yRHZU/hqdefault.jpg', '2013-07-05'),

    ((SELECT s.id FROM season s JOIN title t ON t.id = s.title_id WHERE t.name = 'In a Heartbeat'),
     1, 'In a Heartbeat', '2REkk9SCRn0', 245, TRUE, TRUE, 'https://i.ytimg.com/vi/2REkk9SCRn0/hqdefault.jpg', '2017-07-31'),

    ((SELECT s.id FROM season s JOIN title t ON t.id = s.title_id WHERE t.name = 'Sprite Fright'),
     1, 'Sprite Fright', '_cMxraX_5RE', 629, TRUE, TRUE, 'https://i.ytimg.com/vi/_cMxraX_5RE/hqdefault.jpg', '2021-10-29'),

    ((SELECT s.id FROM season s JOIN title t ON t.id = s.title_id WHERE t.name = 'Charge'),
     1, 'Charge', 'UXqq0ZvbOnk', 249, TRUE, TRUE, 'https://i.ytimg.com/vi/UXqq0ZvbOnk/hqdefault.jpg', '2022-12-16'),

    ((SELECT s.id FROM season s JOIN title t ON t.id = s.title_id WHERE t.name = 'Spring'),
     1, 'Spring', 'WhWc3b3KhnY', 464, TRUE, TRUE, 'https://i.ytimg.com/vi/WhWc3b3KhnY/hqdefault.jpg', '2019-04-04'),

    ((SELECT s.id FROM season s JOIN title t ON t.id = s.title_id WHERE t.name = 'Sintel'),
     1, 'Sintel', 'eRsGyueVLvQ', 888, TRUE, TRUE, 'https://i.ytimg.com/vi/eRsGyueVLvQ/hqdefault.jpg', '2010-09-30'),

    ((SELECT s.id FROM season s JOIN title t ON t.id = s.title_id WHERE t.name = 'Cosmos Laundromat'),
     1, 'First Cycle', 'Y-rmzh0PI3c', 730, TRUE, TRUE, 'https://i.ytimg.com/vi/Y-rmzh0PI3c/hqdefault.jpg', '2015-08-10'),

    ((SELECT s.id FROM season s JOIN title t ON t.id = s.title_id WHERE t.name = 'Big Buck Bunny'),
     1, 'Full Short', 'aqz-KE-bpKQ', 634, TRUE, TRUE, 'https://i.ytimg.com/vi/aqz-KE-bpKQ/hqdefault.jpg', '2008-05-30'),

    ((SELECT s.id FROM season s JOIN title t ON t.id = s.title_id WHERE t.name = 'Caminandes: Llamigos'),
     1, 'Llamigos', 'SkVqJ1SGeL0', 150, TRUE, TRUE, 'https://i.ytimg.com/vi/SkVqJ1SGeL0/hqdefault.jpg', '2016-01-15'),

    ((SELECT s.id FROM season s JOIN title t ON t.id = s.title_id WHERE t.name = 'Wing It!'),
     1, 'Wing It!', 'u9lj-c29dxI', 278, TRUE, TRUE, 'https://i.ytimg.com/vi/u9lj-c29dxI/hqdefault.jpg', '2023-09-29'),

    ((SELECT s.id FROM season s JOIN title t ON t.id = s.title_id WHERE t.name = 'Coffee Run'),
     1, 'Coffee Run', 'PVGeM40dABA', 194, TRUE, TRUE, 'https://i.ytimg.com/vi/PVGeM40dABA/hqdefault.jpg', '2020-05-29'),

    ((SELECT s.id FROM season s JOIN title t ON t.id = s.title_id WHERE t.name = 'Hero (Grease Pencil Short)'),
     1, 'Hero', 'pKmSdY56VtY', 240, TRUE, TRUE, 'https://i.ytimg.com/vi/pKmSdY56VtY/hqdefault.jpg', '2018-04-16');

-- Author links
INSERT INTO title_author (title_id, author_id)
SELECT t.id, a.id FROM title t JOIN author a ON
    (t.name IN ('The Amazing Digital Circus', 'Murder Drones') AND a.name = 'GLITCH')
 OR (t.name = 'The Amazing Digital Circus' AND a.name = 'Gooseworx')
 OR (t.name = 'Lackadaisy' AND a.name = 'Lackadaisy')
 OR (t.name IN ('Hazbin Hotel (YouTube Pilot)', 'Helluva Boss') AND a.name = 'Vivziepop')
 OR (t.name IN ('Double King', 'The Elephants Garden') AND a.name = 'Felix Colgrave')
 OR (t.name = 'In a Heartbeat' AND a.name = 'In a Heartbeat Film')
 OR (t.name IN ('Sprite Fright', 'Charge', 'Spring', 'Sintel', 'Cosmos Laundromat', 'Big Buck Bunny', 'Caminandes: Llamigos', 'Wing It!', 'Coffee Run', 'Hero (Grease Pencil Short)') AND a.name = 'Blender Studio');

-- Genre links
INSERT INTO title_genre (title_id, genre_id)
SELECT t.id, g.id FROM title t JOIN genre g ON
    (t.name = 'The Amazing Digital Circus' AND g.slug IN ('comedy', 'horror', 'surreal', 'mystery'))
 OR (t.name = 'Murder Drones' AND g.slug IN ('sci-fi', 'horror', 'comedy', 'action'))
 OR (t.name = 'Lackadaisy' AND g.slug IN ('action', 'comedy', 'drama'))
 OR (t.name = 'Hazbin Hotel (YouTube Pilot)' AND g.slug IN ('musical', 'comedy', 'fantasy'))
 OR (t.name = 'Helluva Boss' AND g.slug IN ('comedy', 'action', 'fantasy', 'musical'))
 OR (t.name = 'Double King' AND g.slug IN ('surreal', 'horror', 'comedy'))
 OR (t.name = 'The Elephants Garden' AND g.slug IN ('surreal', 'fantasy'))
 OR (t.name = 'In a Heartbeat' AND g.slug IN ('drama', 'slice-of-life'))
 OR (t.name = 'Sprite Fright' AND g.slug IN ('horror', 'comedy'))
 OR (t.name = 'Charge' AND g.slug IN ('sci-fi', 'action', 'drama'))
 OR (t.name = 'Spring' AND g.slug IN ('fantasy', 'drama'))
 OR (t.name = 'Sintel' AND g.slug IN ('fantasy', 'drama', 'action'))
 OR (t.name = 'Cosmos Laundromat' AND g.slug IN ('sci-fi', 'surreal', 'comedy', 'drama'))
 OR (t.name = 'Big Buck Bunny' AND g.slug IN ('comedy', 'slice-of-life'))
 OR (t.name = 'Caminandes: Llamigos' AND g.slug IN ('comedy', 'slice-of-life'))
 OR (t.name = 'Wing It!' AND g.slug IN ('comedy', 'sci-fi'))
 OR (t.name = 'Coffee Run' AND g.slug IN ('drama', 'surreal', 'slice-of-life'))
 OR (t.name = 'Hero (Grease Pencil Short)' AND g.slug IN ('action', 'fantasy'));

-- Tag links
INSERT INTO title_tag (title_id, tag_id)
SELECT t.id, tg.id FROM title t JOIN tag tg ON
    (t.name = 'The Amazing Digital Circus' AND tg.slug IN ('3d', 'dark-comedy', 'surreal', 'psychological', 'pilot', 'indie-studio'))
 OR (t.name = 'Murder Drones' AND tg.slug IN ('3d', 'robots', 'dark-comedy', 'pilot', 'indie-studio'))
 OR (t.name = 'Lackadaisy' AND tg.slug IN ('2d', 'hand-drawn', 'period-piece', 'pilot', 'indie-studio'))
 OR (t.name = 'Hazbin Hotel (YouTube Pilot)' AND tg.slug IN ('2d', 'dark-comedy', 'supernatural', 'pilot'))
 OR (t.name = 'Helluva Boss' AND tg.slug IN ('2d', 'dark-comedy', 'supernatural', 'indie-studio'))
 OR (t.name = 'Double King' AND tg.slug IN ('2d', 'hand-drawn', 'surreal', 'no-dialogue', 'dark-comedy'))
 OR (t.name = 'The Elephants Garden' AND tg.slug IN ('2d', 'hand-drawn', 'surreal', 'no-dialogue'))
 OR (t.name = 'In a Heartbeat' AND tg.slug IN ('3d', 'no-dialogue', 'family'))
 OR (t.name = 'Sprite Fright' AND tg.slug IN ('3d', 'dark-comedy', 'open-movie'))
 OR (t.name = 'Charge' AND tg.slug IN ('3d', 'cyberpunk', 'robots', 'open-movie'))
 OR (t.name = 'Spring' AND tg.slug IN ('3d', 'no-dialogue', 'open-movie', 'adventure'))
 OR (t.name = 'Sintel' AND tg.slug IN ('3d', 'adventure', 'open-movie'))
 OR (t.name = 'Cosmos Laundromat' AND tg.slug IN ('3d', 'surreal', 'psychological', 'open-movie'))
 OR (t.name = 'Big Buck Bunny' AND tg.slug IN ('3d', 'family', 'no-dialogue', 'open-movie'))
 OR (t.name = 'Caminandes: Llamigos' AND tg.slug IN ('3d', 'family', 'no-dialogue', 'open-movie'))
 OR (t.name = 'Wing It!' AND tg.slug IN ('3d', 'family', 'open-movie'))
 OR (t.name = 'Coffee Run' AND tg.slug IN ('3d', 'no-dialogue', 'psychological', 'open-movie'))
 OR (t.name = 'Hero (Grease Pencil Short)' AND tg.slug IN ('2d', 'grease-pencil', 'adventure', 'open-movie'));
