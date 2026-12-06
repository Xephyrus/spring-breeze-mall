import fs from 'node:fs'

// service 接口
const si = 'backend/framework/src/main/java/cn/lili/modules/promotion/service/PointsGoodsCategoryService.java'
let s = fs.readFileSync(si, 'utf8')
s = s.replace('boolean addCategory(PointsGoodsCategory pointsGoodsCategory);', 'boolean addCategory(PointsGoodsCategoryVO pointsGoodsCategory);')
s = s.replace('boolean updateCategory(PointsGoodsCategory pointsGoodsCategory);', 'boolean updateCategory(PointsGoodsCategoryVO pointsGoodsCategory);')
s = s.replace('IPage<PointsGoodsCategory> getCategoryByPage(String name, PageVO page);', 'IPage<PointsGoodsCategoryVO> getCategoryByPage(String name, PageVO page);')
s = s.replace('PointsGoodsCategory getCategoryDetail(String id);', 'PointsGoodsCategoryVO getCategoryDetail(String id);')
if (!s.includes('import cn.lili.modules.promotion.entity.vos.PointsGoodsCategoryVO;')) {
  s = s.replace(/^import /m, 'import cn.lili.modules.promotion.entity.vos.PointsGoodsCategoryVO;\nimport ')
}
fs.writeFileSync(si, s, 'utf8')
console.log('  ✓ service 接口')

// impl
const impl = 'backend/framework/src/main/java/cn/lili/modules/promotion/serviceimpl/PointsGoodsCategoryServiceImpl.java'
let t = fs.readFileSync(impl, 'utf8')
t = t.replace('public boolean addCategory(PointsGoodsCategory pointsGoodsCategory) {', 'public boolean addCategory(PointsGoodsCategoryVO pointsGoodsCategory) {')
t = t.replace('return this.save(pointsGoodsCategory);', 'return this.save(PromotionConvertMapper.INSTANCE.toPointsGoodsCategory(pointsGoodsCategory));')
t = t.replace('public boolean updateCategory(PointsGoodsCategory pointsGoodsCategory) {', 'public boolean updateCategory(PointsGoodsCategoryVO pointsGoodsCategory) {')
t = t.replace('return this.updateById(pointsGoodsCategory);', 'return this.updateById(PromotionConvertMapper.INSTANCE.toPointsGoodsCategory(pointsGoodsCategory));')
t = t.replace('public IPage<PointsGoodsCategory> getCategoryByPage(String name, PageVO page) {', 'public IPage<PointsGoodsCategoryVO> getCategoryByPage(String name, PageVO page) {')
t = t.replace('return this.page(PageUtil.initPage(page), queryWrapper);',
  'return this.page(PageUtil.initPage(page), queryWrapper).convert(PromotionConvertMapper.INSTANCE::toPointsGoodsCategoryVO);')
t = t.replace('public PointsGoodsCategory getCategoryDetail(String id) {', 'public PointsGoodsCategoryVO getCategoryDetail(String id) {')
t = t.replace('return this.checkExist(id);', 'return PromotionConvertMapper.INSTANCE.toPointsGoodsCategoryVO(this.checkExist(id));')
for (const imp of ['cn.lili.modules.promotion.convert.PromotionConvertMapper', 'cn.lili.modules.promotion.entity.vos.PointsGoodsCategoryVO']) {
  if (!t.includes('import ' + imp + ';')) t = t.replace(/^import /m, 'import ' + imp + ';\nimport ')
}
fs.writeFileSync(impl, t, 'utf8')
console.log('  ✓ impl')

// mapper 方法
const m = 'backend/framework/src/main/java/cn/lili/modules/promotion/convert/PromotionConvertMapper.java'
let mt = fs.readFileSync(m, 'utf8')
if (!mt.includes('toPointsGoodsCategory(')) {
  const add = `
    /**
     * 积分商品分类视图 → 实体。
     *
     * @param vo 分类视图
     * @return 实体
     */
    PointsGoodsCategory toPointsGoodsCategory(PointsGoodsCategoryVO vo);

    /**
     * 积分商品分类实体 → 视图。
     *
     * @param entity 实体
     * @return 视图
     */
    PointsGoodsCategoryVO toPointsGoodsCategoryVO(PointsGoodsCategory entity);
`
  const lines = mt.split(/\r?\n/)
  let last = -1
  for (let i = lines.length - 1; i >= 0; i--) { if (lines[i].trim() === '}') { last = i; break } }
  mt = [...lines.slice(0, last), ...add.trim().split('\n'), ...lines.slice(last)].join('\r\n')
  if (!mt.includes('import cn.lili.modules.promotion.entity.vos.PointsGoodsCategoryVO;')) {
    mt = mt.replace(/^import /m, 'import cn.lili.modules.promotion.entity.vos.PointsGoodsCategoryVO;\nimport ')
  }
  fs.writeFileSync(m, mt, 'utf8')
  console.log('  ✓ mapper')
}

// controller 分页返回类型
const c = 'backend/manager-api/src/main/java/cn/lili/controller/manager/promotion/PointsGoodsCategoryManagerController.java'
let ct = fs.readFileSync(c, 'utf8')
ct = ct.replace('public ResultMessage<IPage<PointsGoodsCategory>> page(String name, PageVO page) {', 'public ResultMessage<IPage<PointsGoodsCategoryVO>> page(String name, PageVO page) {')
fs.writeFileSync(c, ct, 'utf8')
console.log('  ✓ controller')
