/**
 * 预约商品工具回归：类型判别、规格匹配、时段状态、部分退款金额、操作权限。
 * 错了会表现为结算仍要地址、约满仍可点、售后金额算错。
 */
import assert from 'node:assert/strict'
import { register } from 'node:module'
import { pathToFileURL } from 'node:url'

register('./ts-resolve-hook.mjs', pathToFileURL('./scripts/'))

const {
  isAppointmentGoods,
  isAppointmentOrder,
  hasAppointmentInCheckout,
  parseServiceModes,
  SERVICE_MODE,
  buildSpecFormatList,
  findSkuIdBySpecSelection,
  getSpecSelectionForSku,
  formatDate,
  formatSlotLabel,
  isSlotFull,
  getSlotAvailableQty,
  slotStatusText,
  computePartialRefundPrice,
  getAppointmentAllowOperation,
  appointmentOrderStatusText,
  buildBookableDateNotice,
} = await import('../utils/appointment-goods.ts')

let failed = 0
function check(title, fn) {
  try {
    fn()
  } catch (e) {
    failed++
    console.error(`  ✗ ${title}: ${e.message}`)
  }
}

check('类型与结算识别', () => {
  assert.equal(isAppointmentGoods('APPOINTMENT_GOODS'), true)
  assert.equal(isAppointmentOrder('APPOINTMENT'), true)
  assert.equal(hasAppointmentInCheckout(null), false)
  assert.equal(
    hasAppointmentInCheckout({
      checkedSkuList: [{ goodsSku: { goodsType: 'APPOINTMENT_GOODS' } }],
    }),
    true
  )
  assert.equal(
    hasAppointmentInCheckout({
      cartList: [{ checkedSkuList: [{ goodsSku: { goodsType: 'PHYSICAL' } }] }],
    }),
    false
  )
})

check('parseServiceModes：数组 / JSON 串 / 逗号串 / 缺省', () => {
  assert.deepEqual(parseServiceModes(null), [SERVICE_MODE.IN_STORE])
  assert.deepEqual(parseServiceModes({ serviceModes: ['ON_SITE'] }), ['ON_SITE'])
  assert.deepEqual(parseServiceModes({ serviceModes: '["IN_STORE","ON_SITE"]' }), [
    'IN_STORE',
    'ON_SITE',
  ])
  assert.deepEqual(parseServiceModes({ serviceModes: 'IN_STORE,ON_SITE' }), [
    'IN_STORE',
    'ON_SITE',
  ])
})

check('规格列表与 sku 匹配', () => {
  const specs = [
    {
      skuId: 's1',
      specValues: [
        { specName: '时长', specValue: '60分钟' },
        { specName: 'images', specValue: 'x.png' },
      ],
    },
    {
      skuId: 's2',
      specValues: [{ specName: '时长', specValue: '90分钟' }],
    },
  ]
  const format = buildSpecFormatList(specs)
  assert.equal(format.length, 1)
  assert.equal(format[0].name, '时长')
  assert.equal(format[0].values.length, 2)
  assert.equal(findSkuIdBySpecSelection(specs, ['60分钟']), 's1')
  assert.equal(findSkuIdBySpecSelection(specs, ['90分钟']), 's2')
  assert.equal(findSkuIdBySpecSelection(specs, ['无']), '')
  assert.deepEqual(getSpecSelectionForSku(specs, 's2'), ['90分钟'])
})

check('日期与时段文案 / 约满', () => {
  assert.equal(formatDate('2026-11-30T12:00:00'), '2026-11-30')
  assert.equal(formatDate(''), '')
  assert.equal(
    formatSlotLabel({
      slotDate: '2026-12-01',
      slotStartTime: '09:00',
      slotEndTime: '10:00',
      showRemainingQty: true,
      availableQty: 3,
    }),
    '2026-12-01 09:00-10:00（余3）'
  )
  assert.equal(isSlotFull(null), true)
  assert.equal(isSlotFull({ availableQty: 0 }), true)
  assert.equal(isSlotFull({ availableQty: 2 }), false)
  assert.equal(getSlotAvailableQty({ capacity: 0, availableQty: 5 }), null)
  assert.equal(getSlotAvailableQty({ capacity: 10, availableQty: 3 }), 3)
  assert.equal(slotStatusText({ availableQty: 0 }), '约满')
  assert.equal(
    slotStatusText({ showRemainingQty: true, availableQty: 4 }),
    '剩余 4'
  )
})

check('部分退款金额按数量比例', () => {
  assert.equal(computePartialRefundPrice({ totalNum: 2, applyRefundPrice: 100 }, 1), 50)
  assert.equal(computePartialRefundPrice({ totalNum: 3, applyRefundPrice: 10 }, 1), 3.33)
  assert.equal(computePartialRefundPrice({ totalNum: 2, applyRefundPrice: 100 }, 2), 100)
  assert.equal(computePartialRefundPrice({ totalNum: 0, applyRefundPrice: 80 }, 1), 80)
})

check('预约单操作权限与状态文案', () => {
  assert.equal(getAppointmentAllowOperation(null), null)
  assert.equal(getAppointmentAllowOperation({ orderType: 'NORMAL' }), null)

  const unpaid = getAppointmentAllowOperation({
    orderType: 'APPOINTMENT',
    orderStatus: 'UNPAID',
    payStatus: 'UNPAID',
  })
  assert.deepEqual(unpaid, {
    cancel: true,
    pay: true,
    rog: false,
    showLogistics: false,
    afterSale: false,
  })

  const paid = getAppointmentAllowOperation({
    orderType: 'APPOINTMENT',
    orderStatus: 'PAID',
    payStatus: 'PAID',
  })
  assert.equal(paid.afterSale, true)
  assert.equal(paid.cancel, false)

  assert.equal(appointmentOrderStatusText('UNPAID'), '待支付')
  assert.equal(appointmentOrderStatusText('CANCELLED'), '已取消')
  assert.equal(appointmentOrderStatusText('COMPLETED'), '已完成')
  assert.equal(appointmentOrderStatusText('PAID'), '待使用')
})

check('可预约日期须知', () => {
  assert.equal(buildBookableDateNotice(null), '')
  assert.equal(buildBookableDateNotice({ bookableDateMode: 'EVERYDAY' }), '可预约日期：每天。')
  assert.match(
    buildBookableDateNotice({
      bookableDateMode: 'CUSTOM',
      customDateStart: '2026-12-01',
      customDateEnd: '2026-12-31',
      customWeekdays: '1,2,3,4,5',
    }),
    /可预约日期：/
  )
})

if (failed) {
  console.error(`appointment-goods: ${failed} failed`)
  process.exit(1)
}
console.log('appointment-goods: ok')
