/**
 * 一些常用的基础方法
 * whetherNavigate 登录后跳转判断
 * unixToDate    将unix时间戳转换为指定格式
 * dateToUnix    将时间转unix时间戳
 * deepClone     对一个对象进行深拷贝
 * formatPrice   货币格式化
 * secrecyMobile 手机号隐私保护
 * randomString  随机生成指定长度的字符串
 */
import { formatPrice } from "@spring-breeze/shared/money";
import { secrecyMobile } from "@spring-breeze/shared/privacy";

export { formatPrice, secrecyMobile };

/**
 * 验证银行卡号（Luhn）
 */
export function checkBankNo(bankNo) {
  // 只接受 15~19 位纯数字：原来空串会走到 `'' == 0` 的宽松比较而误判为合法
  if (!bankNo || !/^\d{15,19}$/.test(String(bankNo))) {
    return false;
  }
  const checkDigit = bankNo.substr(bankNo.length - 1, 1);
  const payload = bankNo.substr(0, bankNo.length - 1);
  const reversed = [];

  for (let i = payload.length - 1; i > -1; i--) {
    reversed.push(payload.substr(i, 1));
  }

  const oddDoubledLt9 = [];
  const oddDoubledGte9 = [];
  const evenDigits = [];
  for (let j = 0; j < reversed.length; j++) {
    if ((j + 1) % 2 == 1) {
      if (parseInt(reversed[j]) * 2 < 9) oddDoubledLt9.push(parseInt(reversed[j]) * 2);
      else oddDoubledGte9.push(parseInt(reversed[j]) * 2);
    } else {
      evenDigits.push(reversed[j]);
    }
  }

  const oddOnes = [];
  const oddTens = [];
  for (let h = 0; h < oddDoubledGte9.length; h++) {
    oddOnes.push(parseInt(oddDoubledGte9[h]) % 10);
    oddTens.push(parseInt(oddDoubledGte9[h]) / 10);
  }

  let sumOddLt9 = 0;
  let sumEven = 0;
  let sumOddOnes = 0;
  let sumOddTens = 0;
  for (let m = 0; m < oddDoubledLt9.length; m++) {
    sumOddLt9 = sumOddLt9 + parseInt(oddDoubledLt9[m]);
  }
  for (let n = 0; n < evenDigits.length; n++) {
    sumEven = sumEven + parseInt(evenDigits[n]);
  }
  for (let p = 0; p < oddOnes.length; p++) {
    sumOddOnes = sumOddOnes + parseInt(oddOnes[p]);
    sumOddTens = sumOddTens + parseInt(String(oddTens[p]));
  }

  const sumTotal =
    parseInt(String(sumOddLt9), 10) +
    parseInt(String(sumEven), 10) +
    parseInt(String(sumOddOnes), 10) +
    parseInt(String(sumOddTens), 10);
  const rem = parseInt(String(sumTotal), 10) % 10 == 0 ? 10 : parseInt(String(sumTotal), 10) % 10;
  const luhnDigit = 10 - rem;
  return checkDigit == luhnDigit;
}

/** @deprecated 使用 checkBankNo */
export const checkBankno = checkBankNo;

/**
 * 登录后跳转判断
 * 计算出当前router路径
 * 1.如果跳转的链接为登录页面或跳转的链接为空页面。则会重新跳转到首页
 * 2.都不满足返回跳转页面
 * @param type  'default' || 'wx'  //返回地址会做判断默认为default
 */

export function whetherNavigate(type = "default") {
  const navigation = getCurrentPages()[getCurrentPages().length - (getCurrentPages().length ) ];
  if (getCurrentPages().length > 1) {
    if (navigation.route == "pages/passport/login") {
      navigationToBack(type);
    } else {
      if (!navigation.route || navigation.route == "undefined") {
        navigationToBack(type);
      } else {
        uni.navigateBack({
          delta: getCurrentPages().length-1,
        });
      }
    }
  } else {
    uni.switchTab({
      url: "/pages/tabbar/home/index",
    });
  }
}

/**
 * 将unix时间戳转换为指定格式
 * @param unix   时间戳【秒】
 * @param format 转换格式
 * @returns {*|string}
 */
export function unixToDate(unix, format) {
  if (!unix) return unix;
  let _format = format || "yyyy-MM-dd hh:mm:ss";
  const d = new Date(unix);
  const o = {
    "M+": d.getMonth() + 1,
    "d+": d.getDate(),
    "h+": d.getHours(),
    "m+": d.getMinutes(),
    "s+": d.getSeconds(),
    "q+": Math.floor((d.getMonth() + 3) / 3),
    S: d.getMilliseconds(),
  };
  if (/(y+)/.test(_format))
    _format = _format.replace(
      RegExp.$1,
      (d.getFullYear() + "").substr(4 - RegExp.$1.length)
    );
  for (const k in o)
    if (new RegExp("(" + k + ")").test(_format))
      _format = _format.replace(
        RegExp.$1,
        RegExp.$1.length === 1 ? o[k] : ("00" + o[k]).substr(("" + o[k]).length)
      );
  return _format;
}

/**
 * 将时间转unix时间戳
 * @param date
 * @returns {number} 【秒】
 */
export function dateToUnix(date) {
  let newStr = date.replace(/:/g, "-");
  newStr = newStr.replace(/ /g, "-");
  const arr = newStr.split("-");
  const datum = new Date(
    Date.UTC(
      arr[0],
      arr[1] - 1,
      arr[2],
      arr[3] - 8 || -8,
      arr[4] || 0,
      arr[5] || 0
    )
  );
  return parseInt(String(datum.getTime() / 1000), 10);
}

/**
 * 随机生成指定长度的字符串
 * @param length
 * @returns {string}
 */
export function randomString(length = 32) {
  const chars =
    "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
  const maxPos = chars.length;
  let _string = "";
  for (let i = 0; i < length; i++) {
    _string += chars.charAt(Math.floor(Math.random() * maxPos));
  }
  return _string;
}

/**
 * 计算传秒数的倒计时【天、时、分、秒】
 * @param seconds
 * @returns {{day : *, hours : *, minutes : *, seconds : *}}
 */

export function countTimeDown(seconds) {
  const leftTime = (time) => {
    if (time < 10) time = "0" + time;
    return time + "";
  };
  return {
    day: leftTime(parseInt(String(seconds / 60 / 60 / 24), 10)),
    hours: leftTime(parseInt(String((seconds / 60 / 60) % 24), 10)),
    minutes: leftTime(parseInt(String((seconds / 60) % 60), 10)),
    seconds: leftTime(parseInt(String(seconds % 60), 10)),
  };
}

function navigationToBack(type) {
  if (type == "wx") {
    // console.log(getCurrentPages().length - 3)
    uni.navigateBack({
      delta: getCurrentPages().length,
    });
  } else {
    uni.switchTab({
      url: "/pages/tabbar/home/index",
    });
  }
}

/**
 * 解析商品相册/图片项，兼容上传组件的 JSON 字符串与纯 URL。
 * 后端 goodsGalleryList 可能同时存在两种格式：
 *   - '{"url":"https://...jpg","name":"x.jpg","status":"finished"}'
 *   - 'https://...jpg'
 * @param {String} item 单个相册项
 * @returns {String} 解析出的图片地址，无法解析时返回空字符串
 */
export function parseGoodsImageUrl(item) {
  if (item === null || item === undefined) return "";
  if (typeof item !== "string") return "";
  const trimmed = item.trim();
  if (!trimmed) return "";
  // 纯 URL 直接返回
  if (/^https?:\/\//.test(trimmed)) return trimmed;
  // JSON 字符串，尝试解析取 url 字段
  if (trimmed.charAt(0) === "{") {
    try {
      const parsed = JSON.parse(trimmed);
      const url = parsed && (parsed.url || parsed.path || parsed.link);
      if (typeof url === "string" && /^https?:\/\//.test(url.trim())) {
        return url.trim();
      }
    } catch (e) {
      // 解析失败时退化为正则提取
    }
    const match = trimmed.match(/https?:\/\/[^\s"'\\}]+/);
    if (match) return match[0];
  }
  return "";
}

/**
 * 计算当前时间到第二天0点的倒计时[秒]
 * @returns {number}
 */
export function theNextDayTime() {
  const nowDate = new Date();
  const time =
    new Date(
      nowDate.getFullYear(),
      nowDate.getMonth(),
      nowDate.getDate() + 1,
      0,
      0,
      0
    ).getTime() - nowDate.getTime();
  return parseInt(String(time / 1000), 10);
}
export default {
  unixToDate,
  dateToUnix,
  formatPrice,
  secrecyMobile,
  randomString,
  countTimeDown,
  theNextDayTime,
  whetherNavigate,
  checkBankNo,
  checkBankno,
  parseGoodsImageUrl,
};
