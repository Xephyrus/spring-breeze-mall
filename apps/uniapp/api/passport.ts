/**
 * Created by Andste on 2018/5/2.
 * 用户认证相关API
 */
import storage from '@/utils/storage';
import {http, Method} from '@/utils/request';
import { md5 } from '@/utils/md5';

/**
 * 普通登录
 * @param username
 * @param password
 * @param captcha
 */
export function login(username, password, captcha) {
  return http.request({
    url: 'passport/login',
    method: Method.POST,
    params: {
      username,
      password: md5(password),
      captcha,
      uuid: storage.getUuid(),
    },
  });
}

/**
 * 验证账户信息
 * @param captcha
 * @param account
 */
export function validAccount(captcha, account) {
  return http.request({
    url: 'passport/find-pwd',
    method: Method.GET,
    params: {
      uuid: storage.getUuid(),
      captcha,
      account,
    },
  });
}

// 保存生物认证登录
export function setBiolofy(params) {
	return http.request({
		url: `passport/login/save/biology`,
		method: 'POST',
		params
	})
}
