<template>
	<text :class="['phone-text', { 'phone-text-callable': callable }]" @click.stop="handleClick">
		{{ displayPhone }}
	</text>
</template>

<script setup>
	import {
		computed
	} from 'vue'
	import {
		maskPhone,
		canCallPhone,
		callPhone
	} from '@/common/phone.js'

	const props = defineProps({
		phone: {
			type: [String, Number],
			default: ''
		},
		allowCall: {
			type: Boolean,
			default: true
		}
	})

	const displayPhone = computed(() => maskPhone(props.phone))
	const callable = computed(() => props.allowCall && canCallPhone(props.phone))

	const handleClick = () => {
		if (!callable.value) {
			return
		}
		callPhone(props.phone)
	}
</script>

<style lang="scss" scoped>
	.phone-text-callable {
		color: #b98d57;
	}
</style>
