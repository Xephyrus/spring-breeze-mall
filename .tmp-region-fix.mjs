import fs from 'node:fs'

// mapper: toRegionVO
const m = 'backend/framework/src/main/java/cn/lili/modules/system/convert/SystemConvertMapper.java'
let mt = fs.readFileSync(m, 'utf8')
if (!mt.includes('toRegionVO')) {
  const add = `
    /**
     * 地区实体 → 地区视图。
     *
     * @param region 地区实体
     * @return 地区视图
     */
    RegionVO toRegionVO(Region region);
`
  const lines = mt.split(/\r?\n/)
  let last = -1
  for (let i = lines.length - 1; i >= 0; i--) { if (lines[i].trim() === '}') { last = i; break } }
  mt = [...lines.slice(0, last), ...add.trim().split('\n'), ...lines.slice(last)].join('\r\n')
  fs.writeFileSync(m, mt, 'utf8')
  console.log('  ✓ mapper')
}

const listConv = 'regionService\n                .getItem(id)\n                .stream()\n                .map(SystemConvertMapper.INSTANCE::toRegionVO)\n                .collect(java.util.stream.Collectors.toList())'

function patch(file, rules) {
  let t = fs.readFileSync(file, 'utf8')
  let miss = 0
  for (const [from, to] of rules) {
    if (!t.includes(from)) { miss++; continue }
    t = t.split(from).join(to)
  }
  for (const imp of ['cn.lili.modules.system.convert.SystemConvertMapper', 'cn.lili.modules.system.entity.vo.RegionVO']) {
    if (!t.includes('import ' + imp + ';')) t = t.replace('import cn.lili.modules.system.service.RegionService;', 'import cn.lili.modules.system.service.RegionService;\nimport ' + imp + ';')
  }
  fs.writeFileSync(file, t, 'utf8')
  console.log('  ✓ ' + file.split('/').pop() + (miss ? '（未匹配 ' + miss + '）' : ''))
}

// buyer/manager/store 三个只读控制器
for (const f of [
  'backend/buyer-api/src/main/java/cn/lili/controller/common/RegionBuyerController.java',
  'backend/manager-api/src/main/java/cn/lili/controller/manager/common/RegionManagerController.java',
  'backend/manager-api/src/main/java/cn/lili/controller/seller/common/RegionStoreController.java',
]) {
  patch(f, [
    ['public ResultMessage<List<Region>> getItem(@PathVariable String id) {', 'public ResultMessage<List<RegionVO>> getItem(@PathVariable String id) {'],
    ['return ResultUtil.data(regionService.getItem(id));', 'return ResultUtil.data(' + listConv + ');'],
  ])
}

// setting 管理端
patch('backend/manager-api/src/main/java/cn/lili/controller/manager/setting/RegionSettingManagerController.java', [
  ['public ResultMessage<Region> get(@PathVariable String id) {', 'public ResultMessage<RegionVO> get(@PathVariable String id) {'],
  ['return ResultUtil.data(regionService.getById(id));', 'return ResultUtil.data(SystemConvertMapper.INSTANCE.toRegionVO(regionService.getById(id)));'],
  ['public ResultMessage<List<Region>> getItem(@PathVariable String id) {', 'public ResultMessage<List<RegionVO>> getItem(@PathVariable String id) {'],
  ['return ResultUtil.data(regionService.getItem(id));', 'return ResultUtil.data(' + listConv + ');'],
  ['public ResultMessage<Region> update(@PathVariable String id, @Valid Region region) {', 'public ResultMessage<RegionVO> update(@PathVariable String id, @Valid Region region) {'],
  ['regionService.updateById(region);\n          return ResultUtil.data(region);', 'regionService.updateById(region);\n          return ResultUtil.data(SystemConvertMapper.INSTANCE.toRegionVO(region));'],
  ['public ResultMessage<Region> save(@Valid Region region) {', 'public ResultMessage<RegionVO> save(@Valid Region region) {'],
  ['regionService.save(region);\n          return ResultUtil.data(region);', 'regionService.save(region);\n          return ResultUtil.data(SystemConvertMapper.INSTANCE.toRegionVO(region));'],
])
