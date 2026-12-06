import fs from 'node:fs'

// 1) mapper 方法
const m = 'backend/framework/src/main/java/cn/lili/modules/goods/convert/GoodsConvertMapper.java'
let mt = fs.readFileSync(m, 'utf8')
if (!mt.includes('toGoodsVO(')) {
  const add = `
    /**
     * 商品实体 → 商品视图。
     *
     * @param goods 商品实体
     * @return 商品视图
     */
    GoodsVO toGoodsVO(Goods goods);

    /**
     * 计量单位实体 → 视图。
     *
     * @param goodsUnit 计量单位
     * @return 计量单位视图
     */
    GoodsUnitVO toGoodsUnitVO(GoodsUnit goodsUnit);
`
  const lines = mt.split(/\r?\n/)
  let last = -1
  for (let i = lines.length - 1; i >= 0; i--) { if (lines[i].trim() === '}') { last = i; break } }
  mt = [...lines.slice(0, last), ...add.trim().split('\n'), ...lines.slice(last)].join('\r\n')
  for (const imp of ['cn.lili.modules.goods.entity.dos.GoodsUnit', 'cn.lili.modules.goods.entity.vos.GoodsUnitVO']) {
    if (!mt.includes('import ' + imp + ';')) mt = mt.replace(/^import /m, 'import ' + imp + ';\nimport ')
  }
  fs.writeFileSync(m, mt, 'utf8')
  console.log('  ✓ mapper')
}

// 2) 供应商标签 VO 补字段
const sv = 'backend/framework/src/main/java/cn/lili/modules/goods/entity/vos/StoreGoodsLabelVO.java'
let st = fs.readFileSync(sv, 'utf8')
if (!st.includes('private String storeId;')) {
  st = st.replace('    private String id;', '    private String id;\n\n    @io.swagger.v3.oas.annotations.media.Schema(description = "店铺ID")\n    private String storeId;\n\n    @io.swagger.v3.oas.annotations.media.Schema(description = "父分类ID")\n    private String parentId;')
  fs.writeFileSync(sv, st, 'utf8')
  console.log('  ✓ StoreGoodsLabelVO 补字段')
}

// 3) 控制器
function patch(file, rules, imports) {
  let t = fs.readFileSync(file, 'utf8')
  let miss = 0
  for (const [from, to] of rules) {
    if (!t.includes(from)) { miss++; continue }
    t = t.split(from).join(to)
  }
  for (const imp of imports) {
    if (!t.includes('import ' + imp + ';')) t = t.replace(/^import /m, 'import ' + imp + ';\nimport ')
  }
  fs.writeFileSync(file, t, 'utf8')
  console.log('  ✓ ' + file.split('/').pop() + (miss ? '（未匹配 ' + miss + '）' : ''))
}

const gm = 'cn.lili.modules.goods.convert.GoodsConvertMapper'
const gvo = 'cn.lili.modules.goods.entity.vos.GoodsVO'
const uvo = 'cn.lili.modules.goods.entity.vos.GoodsUnitVO'

patch('backend/buyer-api/src/main/java/cn/lili/controller/goods/GoodsBuyerController.java', [
  ['public ResultMessage<IPage<Goods>> getByPage(GoodsSearchParams goodsSearchParams) {', 'public ResultMessage<IPage<GoodsVO>> getByPage(GoodsSearchParams goodsSearchParams) {'],
  ['return ResultUtil.data(goodsService.queryByParams(goodsSearchParams));',
   'return ResultUtil.data(goodsService.queryByParams(goodsSearchParams).convert(GoodsConvertMapper.INSTANCE::toGoodsVO));'],
], [gm, gvo])

patch('backend/manager-api/src/main/java/cn/lili/controller/manager/goods/GoodsManagerController.java', [
  ['public ResultMessage<IPage<Goods>> getAuthPage(GoodsSearchParams goodsSearchParams) {', 'public ResultMessage<IPage<GoodsVO>> getAuthPage(GoodsSearchParams goodsSearchParams) {'],
  ['public ResultMessage<IPage<Goods>> getByPage(GoodsSearchParams goodsSearchParams) {', 'public ResultMessage<IPage<GoodsVO>> getByPage(GoodsSearchParams goodsSearchParams) {'],
  ['return ResultUtil.data(goodsService.queryByParams(goodsSearchParams));',
   'return ResultUtil.data(goodsService.queryByParams(goodsSearchParams).convert(GoodsConvertMapper.INSTANCE::toGoodsVO));'],
], [gm, gvo])

patch('backend/manager-api/src/main/java/cn/lili/controller/seller/goods/GoodsStoreController.java', [
  ['public ResultMessage<IPage<Goods>> getByPage(GoodsSearchParams goodsSearchParams) {', 'public ResultMessage<IPage<GoodsVO>> getByPage(GoodsSearchParams goodsSearchParams) {'],
  ['return ResultUtil.data(goodsService.queryByParams(goodsSearchParams));',
   'return ResultUtil.data(goodsService.queryByParams(goodsSearchParams).convert(GoodsConvertMapper.INSTANCE::toGoodsVO));'],
], [gm, gvo])

patch('backend/manager-api/src/main/java/cn/lili/controller/manager/goods/GoodsGroupManagerController.java', [
  ['public ResultMessage<IPage<Goods>> getGoodsByGroup(', 'public ResultMessage<IPage<GoodsVO>> getGoodsByGroup('],
  ['return ResultUtil.data(goodsService.queryByParams(goodsSearchParams));',
   'return ResultUtil.data(goodsService.queryByParams(goodsSearchParams).convert(GoodsConvertMapper.INSTANCE::toGoodsVO));'],
], [gm, gvo])

patch('backend/manager-api/src/main/java/cn/lili/controller/manager/goods/GoodsUnitManagerController.java', [
  ['public ResultMessage<IPage<GoodsUnit>> getByPage(PageVO pageVO) {', 'public ResultMessage<IPage<GoodsUnitVO>> getByPage(PageVO pageVO) {'],
  ['return ResultUtil.data(goodsUnitService.page(PageUtil.initPage(pageVO)));',
   'return ResultUtil.data(goodsUnitService.page(PageUtil.initPage(pageVO)).convert(GoodsConvertMapper.INSTANCE::toGoodsUnitVO));'],
  ['public ResultMessage<GoodsUnit> getById(@NotNull @PathVariable String id) {', 'public ResultMessage<GoodsUnitVO> getById(@NotNull @PathVariable String id) {'],
  ['return ResultUtil.data(goodsUnitService.getById(id));', 'return ResultUtil.data(GoodsConvertMapper.INSTANCE.toGoodsUnitVO(goodsUnitService.getById(id)));'],
  ['public ResultMessage<GoodsUnit> save(@Valid GoodsUnit goodsUnit) {', 'public ResultMessage<GoodsUnitVO> save(@Valid GoodsUnit goodsUnit) {'],
  ['public ResultMessage<GoodsUnit> update(@NotNull @PathVariable String id, @Valid GoodsUnit goodsUnit) {', 'public ResultMessage<GoodsUnitVO> update(@NotNull @PathVariable String id, @Valid GoodsUnit goodsUnit) {'],
  ['return ResultUtil.data(goodsUnit);', 'return ResultUtil.data(GoodsConvertMapper.INSTANCE.toGoodsUnitVO(goodsUnit));'],
], [gm, uvo])

patch('backend/manager-api/src/main/java/cn/lili/controller/seller/goods/GoodsUnitStoreController.java', [
  ['public ResultMessage<IPage<GoodsUnit>> getByPage(PageVO pageVO) {', 'public ResultMessage<IPage<GoodsUnitVO>> getByPage(PageVO pageVO) {'],
  ['return ResultUtil.data(goodsUnitService.page(PageUtil.initPage(pageVO)));',
   'return ResultUtil.data(goodsUnitService.page(PageUtil.initPage(pageVO)).convert(GoodsConvertMapper.INSTANCE::toGoodsUnitVO));'],
], [gm, uvo])
