export const LIST_PAGE_SIZE = 20

export function showListLoading(title = '加载中') {
	uni.showLoading({
		title,
		mask: true
	})
}

export function hideListLoading() {
	uni.hideLoading()
}

export function mergePageRecords(currentList, nextList, reset) {
	return reset ? nextList : currentList.concat(nextList)
}

export function shouldLoadNextPage(listLength, total, pageSize = LIST_PAGE_SIZE) {
	return listLength < total && listLength > 0 && listLength % pageSize === 0
}

export function nextPageNo(currentPage, listLength, pageSize = LIST_PAGE_SIZE) {
	return listLength >= pageSize ? currentPage + 1 : currentPage
}
