/** 用户中心侧边菜单项 */
export interface UserMenuItem {
  icon: string;
  title: string;
  path?: string;
  children?: UserMenuItem[];
  [key: string]: unknown;
}

/** 一级菜单（含 menus 子项） */
export interface UserMenuGroup extends UserMenuItem {
  menus: UserMenuItem[];
}
//  * icon  图标
//  * title 一级菜单
//  * display 是否显示菜单
//  * menus 菜单栏
//  * path路径  router 配置的

// 订单中心
const order = [
  {
    icon: "List",
    title: "订单中心",
    menus: [
      {
        icon: "Goods",
        title: "我的订单",
        path: "my-order",
      },
      {
        icon: "Location",
        title: "收货地址",
        path: "my-address",
      },
      {
        icon: "RefreshLeft",
        title: "售后订单",
        path: "after-sale",
      },
    ],
    display: true,
  },
];

// 会员中心
const member = [
  {
    icon: "User",
    title: "会员中心",
    menus: [
      {
        icon: "User",
        title: "用户信息",
        path: "profile",
      },
      {
        icon: "Lock",
        title: "账户安全",
        path: "account-safe",
      },
      {
        icon: "Bell",
        title: "我的消息",
        path: "msg-list",
      },
      {
        icon: "Clock",
        title: "我的足迹",
        path: "my-tracks",
      },

      {
        icon: "Star",
        title: "我的收藏",
        path: "favorites",
      },
      {
        icon: "ChatDotRound",
        title: "我的评论",
        path: "comment-list",
      },
      {
        icon: "Warning",
        title: "我的投诉",
        path: "complain-list",
      },
      {
        icon: "Coin",
        title: "我的积分",
        path: "point",
      },
      {
        icon: "Trophy",
        title: "我的等级",
        path: "member-grade",
      },
      {
        icon: "Ticket",
        title: "我的优惠券",
        path: "coupons",
      },
      {
        icon: "Wallet",
        title: "我的余额",
        path: "money-management",
      },
      {
        icon: "Present",
        title: "我的礼品卡",
        path: "my-gift-cards",
      },
    ],
    display: true,
  },
];

// 活动中心
// const activity = [{
//   icon: '',
//   title: '活动中心',
//   menus: [
//     // {
//     //   icon: '',
//     //   title: '拍卖活动',
//     //   path: 'my-order',
//     // },
//     // {
//     //   icon: '',
//     //   title: '夺宝奇兵',
//     //   path: 'my-order',
//     // },
//   ],
//   display: true
// }]

const menuList: UserMenuGroup[] = [];
menuList.push(order[0], member[0]);

export default menuList;
