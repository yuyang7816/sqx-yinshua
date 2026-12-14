import {
	defaultService,
	getServiceByTitle
} from '@/common/serviceCatalog.js'

const STORAGE_KEY = 'selectedService'

const readStorage = fallback => {
	const value = uni.getStorageSync(STORAGE_KEY)
	if (value === '' || value === null || typeof value === 'undefined') {
		return fallback
	}
	return value
}

const writeStorage = value => {
	uni.setStorageSync(STORAGE_KEY, value)
	return value
}

const normalizeSelectedService = service => {
	if (!service) {
		return defaultService
	}
	if (typeof service === 'string') {
		return getServiceByTitle(service)
	}
	return getServiceByTitle(service.title)
}

export const getSelectedServiceInfo = () => normalizeSelectedService(readStorage(defaultService))

export const getSelectedService = () => getSelectedServiceInfo().title

export const setSelectedService = service => writeStorage(normalizeSelectedService(service))
