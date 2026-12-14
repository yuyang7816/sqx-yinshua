export const defaultCases = [{
	id: 'case-family-memory',
	caseType: 'library',
	title: '把爷爷年轻时的照片修好了，全家人都很感动。',
	subtitle: '民国老照片破损修复',
	serviceTitle: '老照片修复',
	scene: '照片边缘破损严重，人物面部存在霉斑与折痕。',
	highlights: ['去除霉斑污渍', '补全人物轮廓', '提升整体清晰度'],
	story: '用户希望在家族聚会前，把祖辈年轻时期的合影重新整理成可以冲印留存的版本。修复后用于家庭纪念册和客厅摆台。',
	result: '保留了原照片的年代感，同时让面部五官、服饰细节和背景层次更加完整。'
}, {
	id: 'case-old-days',
	caseType: 'library',
	title: '模糊的旧时光重新清晰，记忆也跟着亮起来。',
	subtitle: '旧照片高清增强案例',
	serviceTitle: '高清超清',
	scene: '原始翻拍图存在明显模糊和灰雾感，人物主体不够突出。',
	highlights: ['增强主体细节', '优化明暗层次', '改善翻拍模糊感'],
	story: '用户整理老相册时发现一张童年全家福，只剩翻拍图，希望做成电子相框长期展示。',
	result: '人物边缘更清晰，画面通透度提升，适合继续保存或冲印。'
}]

export const getCaseById = id => defaultCases.find(item => item.id === id) || null
