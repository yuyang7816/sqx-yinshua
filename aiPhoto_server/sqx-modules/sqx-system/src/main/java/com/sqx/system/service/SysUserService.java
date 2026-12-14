package com.sqx.system.service;

import com.sqx.common.mybatis.utils.PageUtils;
import com.sqx.system.db.entity.SysUserEntity;

import java.util.List;
import java.util.Map;
import java.util.Set;


/**
 * 系统用户
 *
 */
public interface SysUserService {

	PageUtils queryPage(Map<String, Object> params);

	/**
	 * 查询用户的所有权限
	 * @param userId  用户ID
	 */
	List<String> queryAllPerms(Long userId);

	/**
	 * 按用户重新计算权限并写入缓存。超级管理员返回全部菜单权限。
	 */
	Set<String> refreshPermissionCache(Long userId);
	
	/**
	 * 查询用户的所有菜单ID
	 */
	List<Long> queryAllMenuId(Long userId);

	/**
	 * 根据用户名，查询系统用户
	 */
	SysUserEntity queryByUserName(String username);

	/**
	 * 保存用户
	 */
	void saveUser(SysUserEntity user);
	
	/**
	 * 修改用户
	 */
	void update(SysUserEntity user);
	
	/**
	 * 删除用户
	 */
	void deleteBatch(Long[] userIds);

	/**
	 * 修改密码
	 * @param userId       用户ID
	 * @param password     原密码
	 * @param newPassword  新密码
	 */
	boolean updatePassword(Long userId, String password, String newPassword);
}
