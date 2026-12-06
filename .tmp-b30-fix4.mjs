import fs from 'node:fs'

function patch(file, rules, imports) {
  let t = fs.readFileSync(file, 'utf8')
  let miss = []
  for (const [from, to] of rules) {
    if (!t.includes(from)) { miss.push(from.slice(0, 45)); continue }
    t = t.split(from).join(to)
  }
  for (const imp of imports) {
    if (!t.includes('import ' + imp + ';')) t = t.replace(/^import /m, 'import ' + imp + ';\nimport ')
  }
  fs.writeFileSync(file, t, 'utf8')
  console.log('  ✓ ' + file.split('/').pop() + (miss.length ? '（未匹配：' + miss.join(' | ') + '）' : ''))
}

const LC = 'cn.lili.modules.live.convert.LiveConvertMapper'

patch('backend/manager-api/src/main/java/cn/lili/controller/manager/live/LiveCouponManagerController.java', [
  ['public ResultMessage<LiveCoupon> getByCouponId(', 'public ResultMessage<LiveCouponVO> getByCouponId('],
  ['return ResultUtil.data(liveCouponService.getById(couponId));',
   'return ResultUtil.data(LiveConvertMapper.INSTANCE.toLiveCouponVO(liveCouponService.getById(couponId)));'],
  ['public ResultMessage<List<LiveCoupon>> getByLiveId(', 'public ResultMessage<List<LiveCouponVO>> getByLiveId('],
  ['return ResultUtil.data(liveCouponService.liveCouponList(liveId));',
   'return ResultUtil.data(liveCouponService.liveCouponList(liveId).stream()\n                  .map(LiveConvertMapper.INSTANCE::toLiveCouponVO)\n                  .collect(java.util.stream.Collectors.toList()));'],
], [LC, 'cn.lili.modules.live.entity.vos.LiveCouponVO'])

patch('backend/manager-api/src/main/java/cn/lili/controller/manager/live/LiveUserManagerController.java', [
  ['public ResultMessage<IPage<LiveUser>> getByPage(LiveUserSearchDTO liveUserSearchDTO) {', 'public ResultMessage<IPage<LiveUserVO>> getByPage(LiveUserSearchDTO liveUserSearchDTO) {'],
  ['return ResultUtil.data(liveUserService.queryLiveUserList(liveUserSearchDTO));',
   'return ResultUtil.data(liveUserService\n                  .queryLiveUserList(liveUserSearchDTO)\n                  .convert(LiveConvertMapper.INSTANCE::toLiveUserVO));'],
], [LC, 'cn.lili.modules.live.entity.vos.LiveUserVO'])

patch('backend/buyer-api/src/main/java/cn/lili/controller/live/LiveUserBuyerController.java', [
  ['public ResultMessage<LiveUser> viewUser(@RequestParam String liveRoomId) {', 'public ResultMessage<LiveUserVO> viewUser(@RequestParam String liveRoomId) {'],
  ['return ResultUtil.data(liveOperateService.checkLiveUser(liveRoomId));',
   'return ResultUtil.data(LiveConvertMapper.INSTANCE.toLiveUserVO(\n                  liveOperateService.checkLiveUser(liveRoomId)));'],
], [LC, 'cn.lili.modules.live.entity.vos.LiveUserVO'])

// LiveBlock 分页
patch('backend/manager-api/src/main/java/cn/lili/controller/manager/live/LiveBlockManagerController.java', [
  ['public IPage<LiveBlock> liveBlockPage(PageVO page) {', 'public IPage<LiveBlockVO> liveBlockPage(PageVO page) {'],
  ['return liveBlockService.liveBlockPage(page);',
   'return liveBlockService.liveBlockPage(page).convert(LiveConvertMapper.INSTANCE::toLiveBlockVO);'],
], [LC, 'cn.lili.modules.live.entity.vos.LiveBlockVO'])

// Studio：两个方法签名说谎
patch('backend/manager-api/src/main/java/cn/lili/controller/seller/other/broadcast/StudioStoreController.java', [
  ['public ResultMessage<Studio> deleteInRoom(@PathVariable Integer roomId, @PathVariable Integer liveGoodsId) {', 'public ResultMessage<Object> deleteInRoom(@PathVariable Integer roomId, @PathVariable Integer liveGoodsId) {'],
  ['public ResultMessage<Studio> push(', 'public ResultMessage<Object> push('],
], [])
