import fs from 'node:fs'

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

const P = 'cn.lili.modules.procurement.convert.ProcurementConvertMapper'
const IP = 'cn.lili.modules.procurement.entity.vos.InventoryCountItemVO'

patch('backend/manager-api/src/main/java/cn/lili/controller/manager/procurement/InventoryCountManagerController.java', [
  ['public ResultMessage<IPage<InventoryCountItem>> itemsPage(', 'public ResultMessage<IPage<InventoryCountItemVO>> itemsPage('],
  ['return ResultUtil.data(inventoryCountItemService.pageByCountId(count.getId(), page, goodsName));',
   'return ResultUtil.data(inventoryCountItemService\n                  .pageByCountId(count.getId(), page, goodsName)\n                  .convert(ProcurementConvertMapper.INSTANCE::toInventoryCountItemVO));'],
  ['public ResultMessage<List<InventoryCountItem>> download(@PathVariable String id) {', 'public ResultMessage<List<InventoryCountItemVO>> download(@PathVariable String id) {'],
  ['return ResultUtil.data(inventoryCountItemService.listByCountId(count.getId()));',
   'return ResultUtil.data(inventoryCountItemService.listByCountId(count.getId()).stream()\n                  .map(ProcurementConvertMapper.INSTANCE::toInventoryCountItemVO)\n                  .collect(java.util.stream.Collectors.toList()));'],
], [P, IP])

patch('backend/manager-api/src/main/java/cn/lili/controller/seller/procurement/InventoryCountStoreController.java', [
  ['public ResultMessage<IPage<InventoryCountItem>> itemsPage(', 'public ResultMessage<IPage<InventoryCountItemVO>> itemsPage('],
  ['return ResultUtil.data(inventoryCountItemService.pageByCountId(count.getId(), page, goodsName));',
   'return ResultUtil.data(inventoryCountItemService\n                  .pageByCountId(count.getId(), page, goodsName)\n                  .convert(ProcurementConvertMapper.INSTANCE::toInventoryCountItemVO));'],
  ['public ResultMessage<List<InventoryCountItem>> download(@PathVariable String id) {', 'public ResultMessage<List<InventoryCountItemVO>> download(@PathVariable String id) {'],
  ['return ResultUtil.data(inventoryCountItemService.listByCountId(count.getId()));',
   'return ResultUtil.data(inventoryCountItemService.listByCountId(count.getId()).stream()\n                  .map(ProcurementConvertMapper.INSTANCE::toInventoryCountItemVO)\n                  .collect(java.util.stream.Collectors.toList()));'],
], [P, IP])

const GM = 'cn.lili.modules.goods.convert.GoodsConvertMapper'
const CV = 'cn.lili.modules.goods.entity.vos.CategoryVO'

patch('backend/manager-api/src/main/java/cn/lili/controller/manager/goods/CategoryManagerController.java', [
  ['public ResultMessage<List<Category>> list(@PathVariable String parentId) {', 'public ResultMessage<List<CategoryVO>> list(@PathVariable String parentId) {'],
  ['return ResultUtil.data(this.categoryService.dbList(parentId));',
   'return ResultUtil.data(this.categoryService.dbList(parentId).stream()\n                  .map(GoodsConvertMapper.INSTANCE::toCategoryVO)\n                  .collect(java.util.stream.Collectors.toList()));'],
  ['public ResultMessage<Category> saveCategory(@Valid Category category) {', 'public ResultMessage<CategoryVO> saveCategory(@Valid Category category) {'],
  ['return ResultUtil.data(category);', 'return ResultUtil.data(GoodsConvertMapper.INSTANCE.toCategoryVO(category));'],
  ['public ResultMessage<Category> delAllByIds(@NotNull @PathVariable String id) {', 'public ResultMessage<Object> delAllByIds(@NotNull @PathVariable String id) {'],
], [GM, CV])

patch('backend/manager-api/src/main/java/cn/lili/controller/manager/goods/CategoryBrandManagerController.java', [
  ['public ResultMessage<List<Category>> getBrandCategory(@PathVariable String brandId) {', 'public ResultMessage<List<CategoryVO>> getBrandCategory(@PathVariable String brandId) {'],
  ['return ResultUtil.data(categoryBrandService.getBrandCategoryList(brandId));',
   'return ResultUtil.data(categoryBrandService.getBrandCategoryList(brandId).stream()\n                  .map(GoodsConvertMapper.INSTANCE::toCategoryVO)\n                  .collect(java.util.stream.Collectors.toList()));'],
], [GM, CV])
