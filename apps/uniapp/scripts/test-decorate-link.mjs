/**
 * 装修链接解析：只认固定 type + id，禁止任意 URL；错了会跳到空页或外链。
 */
import assert from 'node:assert/strict'
import { register } from 'node:module'
import { pathToFileURL } from 'node:url'

register('./ts-resolve-hook.mjs', pathToFileURL('./scripts/'))

const { resolveDecorateLink } = await import('../utils/decorate-link.ts')

let failed = 0
function check(title, fn) {
  try {
    fn()
  } catch (e) {
    failed++
    console.error(`  ✗ ${title}: ${e.message}`)
  }
}

check('空 / 非对象 → null', () => {
  assert.equal(resolveDecorateLink(null), null)
  assert.equal(resolveDecorateLink('x'), null)
})

check('goods 要有 id + goodsId', () => {
  assert.equal(resolveDecorateLink({ ___type: 'goods', id: '1' }), null)
  assert.deepEqual(
    resolveDecorateLink({ ___type: 'goods', id: '1', goodsId: 'g2' }),
    { url: '/pages/product/goods?id=1&goodsId=g2' }
  )
})

check('shops / special / couponPackage', () => {
  assert.deepEqual(resolveDecorateLink({ ___type: 'shops', id: '9' }), {
    url: '/pages/product/shopPage?id=9',
  })
  assert.deepEqual(resolveDecorateLink({ ___type: 'special', id: 'sp1' }), {
    url: '/pages/tabbar/special/special?id=sp1',
  })
  assert.deepEqual(resolveDecorateLink({ type: 'couponPackage', id: 'c1' }), {
    url: '/pages/promotion/coupon-pack?id=c1',
  })
})

check('other 按 originalType 或 title 映射固定入口', () => {
  assert.deepEqual(resolveDecorateLink({ ___type: 'other', originalType: 'home' }), {
    title: '首页',
    url: '/pages/tabbar/home/index',
    tabBar: true,
  })
  assert.deepEqual(resolveDecorateLink({ ___type: 'other', title: '购物车' }), {
    title: '购物车',
    url: '/pages/tabbar/cart/cartList',
    tabBar: true,
  })
  assert.equal(resolveDecorateLink({ ___type: 'other', title: '未知入口' }), null)
})

check('嵌套 url 对象兼容', () => {
  assert.deepEqual(
    resolveDecorateLink({ url: { ___type: 'category', id: 'cat' } }),
    { url: '/pages/navigation/search/searchPage?category=cat' }
  )
})

check('未知 type → null', () => {
  assert.equal(resolveDecorateLink({ ___type: 'evil', url: 'https://evil.test' }), null)
})

if (failed) {
  console.error(`decorate-link: ${failed} failed`)
  process.exit(1)
}
console.log('decorate-link: ok')
