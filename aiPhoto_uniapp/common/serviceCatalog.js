export const serviceCatalog = [{
	title: '老照片修复',
	price: '¥9.90',
	priceText: '¥9.9',
	desc: '破损/去褶皱/去霉斑',
	icon: 'photo',
	color: '#d3ab72',
	bg: 'linear-gradient(180deg, #fbf2e4 0%, #fff7ef 100%)'
}, {
	title: '高清超清',
	price: '¥19.90',
	priceText: '¥19.9',
	desc: '模糊变清晰/人脸优化',
	icon: 'search',
	color: '#5a95ff',
	bg: 'linear-gradient(180deg, #edf4ff 0%, #f5f9ff 100%)'
}, {
	title: '黑白上色',
	price: '¥24.90',
	priceText: '¥24.9',
	desc: '智能还原真实色彩',
	icon: 'chat',
	color: '#4abf79',
	bg: 'linear-gradient(180deg, #ebfaf0 0%, #f4fff7 100%)'
}, {
	title: '无损放大',
	price: '¥24.90',
	priceText: '¥24.9',
	desc: '2-4 倍细节增强',
	icon: 'grid',
	color: '#b176ff',
	bg: 'linear-gradient(180deg, #f7efff 0%, #fbf7ff 100%)'
}]

export const defaultService = serviceCatalog[0]

export const getServiceByTitle = title => serviceCatalog.find(item => item.title === title) || defaultService
