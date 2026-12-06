import fs from 'node:fs'
const m = 'backend/framework/src/main/java/cn/lili/modules/live/convert/LiveConvertMapper.java'
let mt = fs.readFileSync(m, 'utf8')
if (!mt.includes('toLiveRoomVO(LiveRoom')) {
  const add = `
    /**
     * 直播间实体 → 直播间视图。
     *
     * @param liveRoom 直播间实体
     * @return 直播间视图
     */
    LiveRoomVO toLiveRoomVO(LiveRoom liveRoom);
`
  const lines = mt.split(/\r?\n/)
  let last = -1
  for (let i = lines.length - 1; i >= 0; i--) { if (lines[i].trim() === '}') { last = i; break } }
  mt = [...lines.slice(0, last), ...add.trim().split('\n'), ...lines.slice(last)].join('\r\n')
  fs.writeFileSync(m, mt, 'utf8')
  console.log('  ✓ mapper')
}

function patch(file, rules) {
  let t = fs.readFileSync(file, 'utf8')
  let miss = 0
  for (const [from, to] of rules) {
    if (!t.includes(from)) { miss++; continue }
    t = t.split(from).join(to)
  }
  if (!t.includes('import cn.lili.modules.live.convert.LiveConvertMapper;')) t = t.replace('import cn.lili.modules.live.service.LiveRoomService;', 'import cn.lili.modules.live.convert.LiveConvertMapper;\nimport cn.lili.modules.live.service.LiveRoomService;')
  fs.writeFileSync(file, t, 'utf8')
  console.log('  ✓ ' + file.split('/').pop() + (miss ? '（未匹配 ' + miss + '）' : ''))
}

patch('backend/manager-api/src/main/java/cn/lili/controller/manager/live/LiveRoomManagerController.java', [
  ['public ResultMessage<IPage<LiveRoom>> getByPage(LiveRoomSearchDTO liveRoomSearchDTO) {', 'public ResultMessage<IPage<LiveRoomVO>> getByPage(LiveRoomSearchDTO liveRoomSearchDTO) {'],
  ['return ResultUtil.data(liveRoomService.queryPage(liveRoomSearchDTO));',
   'return ResultUtil.data(liveRoomService\n                  .queryPage(liveRoomSearchDTO)\n                  .convert(LiveConvertMapper.INSTANCE::toLiveRoomVO));'],
  ['public ResultMessage<List<LiveRoom>> getList(LiveRoomSearchDTO liveRoomSearchDTO) {', 'public ResultMessage<List<LiveRoomVO>> getList(LiveRoomSearchDTO liveRoomSearchDTO) {'],
  ['return ResultUtil.data(liveRoomService.queryList(liveRoomSearchDTO));',
   'return ResultUtil.data(liveRoomService.queryList(liveRoomSearchDTO).stream()\n                  .map(LiveConvertMapper.INSTANCE::toLiveRoomVO)\n                  .collect(java.util.stream.Collectors.toList()));'],
  ['public ResultMessage<LiveRoom> save(@RequestBody LiveRoom liveRoom) {', 'public ResultMessage<LiveRoomVO> save(@RequestBody LiveRoom liveRoom) {'],
  ['return ResultUtil.data(liveRoom);', 'return ResultUtil.data(LiveConvertMapper.INSTANCE.toLiveRoomVO(liveRoom));'],
  ['public ResultMessage<LiveRoom> update(@NotNull(message = "直播流ID不能为空") @PathVariable String id,', 'public ResultMessage<LiveRoomVO> update(@NotNull(message = "直播流ID不能为空") @PathVariable String id,'],
])

patch('backend/buyer-api/src/main/java/cn/lili/controller/live/LiveRoomBuyerController.java', [
  ['public ResultMessage<IPage<LiveRoom>> getByPage(LiveRoomSearchDTO liveRoomSearchDTO) {', 'public ResultMessage<IPage<LiveRoomVO>> getByPage(LiveRoomSearchDTO liveRoomSearchDTO) {'],
  ['return ResultUtil.data(liveRoomService.queryPage(liveRoomSearchDTO));',
   'return ResultUtil.data(liveRoomService\n                  .queryPage(liveRoomSearchDTO)\n                  .convert(LiveConvertMapper.INSTANCE::toLiveRoomVO));'],
  ['public ResultMessage<List<LiveRoom>> getList(LiveRoomSearchDTO liveRoomSearchDTO) {', 'public ResultMessage<List<LiveRoomVO>> getList(LiveRoomSearchDTO liveRoomSearchDTO) {'],
  ['return ResultUtil.data(liveRoomService.queryList(liveRoomSearchDTO));',
   'return ResultUtil.data(liveRoomService.queryList(liveRoomSearchDTO).stream()\n                  .map(LiveConvertMapper.INSTANCE::toLiveRoomVO)\n                  .collect(java.util.stream.Collectors.toList()));'],
])
