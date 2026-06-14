-- V9: 模板中心
CREATE TABLE templates (
  id BIGSERIAL PRIMARY KEY,
  category VARCHAR(64) NOT NULL,
  title VARCHAR(500) NOT NULL,
  description TEXT,
  content TEXT NOT NULL,
  usage_count INT DEFAULT 0,
  is_premium BOOLEAN DEFAULT FALSE,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX idx_templates_category ON templates(category);

-- 预置模板
INSERT INTO templates (category, title, description, content) VALUES
('TITLE', '小红书种草标题', '适合美妆护肤品类', '✨{产品名}真的是我的年度爱用！{X}天用下来{效果}\n谁懂啊家人们{痛点共鸣}\n#话题1 #话题2'),
('TITLE', '抖音爆款悬念标题', '适合各种品类', '千万别{做某事}！除非你{条件}\n第{X}个我直接跪了\n看完你会回来谢我'),
('SCRIPT', '30秒口播脚本结构', '适合单人拍摄', '00:00-00:03 痛点钩子："你是不是也遇到{问题}？"\n00:03-00:12 体验过程："{产品}用了{X}天"\n00:12-00:22 效果展示：前后对比\n00:22-00:28 推荐理由：3点\n00:28-00:30 引导互动：评论区'),
('SCRIPT', '60秒Vlog脚本结构', '适合探店/日常', '00:00-00:05 封面+标题+钩子\n00:05-00:20 场景A：{地点1}第一印象\n00:20-00:35 场景B：{地点2}深度体验\n00:35-00:50 总结：值不值得去\n00:50-00:60 下期预告+关注引导'),
('REVIEW', '完播率诊断表', '数据复盘模板', '## 完播率诊断\n- 3秒流失率：___%（目标<30%）\n- 15秒留存率：___%（目标>60%）\n- 完播率：___%（目标>30%）\n## 问题定位\n- 开头钩子分：___/10\n- 中段信息密度：___/10\n- 结尾引导：___/10\n## 优化方向'),
('SHOOTING', '口播拍摄清单', '适合单人室内', '- [ ] 手机横屏/竖屏确定\n- [ ] 补光灯角度调整\n- [ ] 麦克风连接测试\n- [ ] 背景整洁无杂物\n- [ ] 镜头在视线高度\n- [ ] 提词器/大纲在手边\n- [ ] 录制前试讲一遍');
