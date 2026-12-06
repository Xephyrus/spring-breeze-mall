import fs from 'node:fs'

// mapper
const m = 'backend/framework/src/main/java/cn/lili/modules/page/convert/PageConvertMapper.java'
let mt = fs.readFileSync(m, 'utf8')
if (!mt.includes('toPageDataDetailVO')) {
  const add = `
    /**
     * 页面实体 → 页面详情视图。
     *
     * @param pageData 页面实体
     * @return 页面详情视图
     */
    PageDataDetailVO toPageDataDetailVO(PageData pageData);
`
  const lines = mt.split(/\r?\n/)
  let last = -1
  for (let i = lines.length - 1; i >= 0; i--) { if (lines[i].trim() === '}') { last = i; break } }
  mt = [...lines.slice(0, last), ...add.trim().split('\n'), ...lines.slice(last)].join('\r\n')
  for (const imp of ['cn.lili.modules.page.entity.dos.PageData', 'cn.lili.modules.page.entity.vos.PageDataDetailVO']) {
    if (!mt.includes('import ' + imp + ';')) mt = mt.replace(/^import /m, 'import ' + imp + ';\nimport ')
  }
  fs.writeFileSync(m, mt, 'utf8')
  console.log('  ✓ mapper')
}

function patch(file, rules) {
  let t = fs.readFileSync(file, 'utf8')
  for (const [from, to] of rules) {
    if (!t.includes(from)) { console.log('  ! 未匹配 ' + file.split('/').pop() + ': ' + from.slice(0, 60)); continue }
    t = t.split(from).join(to)
  }
  for (const imp of ['cn.lili.modules.page.convert.PageConvertMapper', 'cn.lili.modules.page.entity.vos.PageDataDetailVO']) {
    if (!t.includes('import ' + imp + ';')) t = t.replace('import cn.lili.modules.page.service.PageDataService;', 'import cn.lili.modules.page.service.PageDataService;\nimport ' + imp + ';')
  }
  fs.writeFileSync(file, t, 'utf8')
  console.log('  ✓ ' + file.split('/').pop())
}

patch('backend/manager-api/src/main/java/cn/lili/controller/manager/other/PageDataManagerController.java', [
  ['public ResultMessage<PageData> getPageData(', 'public ResultMessage<PageDataDetailVO> getPageData('],
  ['return ResultUtil.data(pageDataService.getById(id));', 'return ResultUtil.data(PageConvertMapper.INSTANCE.toPageDataDetailVO(pageDataService.getById(id)));'],
  ['public ResultMessage<PageData> addPageData(@Valid PageData pageData) {', 'public ResultMessage<PageDataDetailVO> addPageData(@Valid PageData pageData) {'],
  ['return ResultUtil.data(pageDataService.addPageData(pageData));', 'return ResultUtil.data(PageConvertMapper.INSTANCE.toPageDataDetailVO(pageDataService.addPageData(pageData)));'],
  ['public ResultMessage<PageData> updatePageData(', 'public ResultMessage<PageDataDetailVO> updatePageData('],
  ['return ResultUtil.data(pageDataService.updatePageData(pageData));', 'return ResultUtil.data(PageConvertMapper.INSTANCE.toPageDataDetailVO(pageDataService.updatePageData(pageData)));'],
  ['public ResultMessage<PageData> release(@Parameter(description = "页面ID", required = true) @PathVariable String id) {', 'public ResultMessage<PageDataDetailVO> release(\n              @Parameter(description = "页面ID", required = true) @PathVariable String id) {'],
  ['return ResultUtil.data(pageDataService.releasePageData(id));', 'return ResultUtil.data(PageConvertMapper.INSTANCE.toPageDataDetailVO(pageDataService.releasePageData(id)));'],
])

patch('backend/manager-api/src/main/java/cn/lili/controller/seller/settings/PageDataStoreController.java', [
  ['public ResultMessage<PageData> getPageData(', 'public ResultMessage<PageDataDetailVO> getPageData('],
  ['return ResultUtil.data(pageDataService.getById(id));', 'return ResultUtil.data(PageConvertMapper.INSTANCE.toPageDataDetailVO(pageDataService.getById(id)));'],
  ['public ResultMessage<PageData> addPageData(@Valid PageData pageData) {', 'public ResultMessage<PageDataDetailVO> addPageData(@Valid PageData pageData) {'],
  ['return ResultUtil.data(pageDataService.addPageData(pageData));', 'return ResultUtil.data(PageConvertMapper.INSTANCE.toPageDataDetailVO(pageDataService.addPageData(pageData)));'],
  ['public ResultMessage<PageData> updatePageData(', 'public ResultMessage<PageDataDetailVO> updatePageData('],
  ['return ResultUtil.data(pageDataService.updatePageData(pageData));', 'return ResultUtil.data(PageConvertMapper.INSTANCE.toPageDataDetailVO(pageDataService.updatePageData(pageData)));'],
  ['public ResultMessage<PageData> release(', 'public ResultMessage<PageDataDetailVO> release('],
  ['return ResultUtil.data(pageDataService.releasePageData(id));', 'return ResultUtil.data(PageConvertMapper.INSTANCE.toPageDataDetailVO(pageDataService.releasePageData(id)));'],
])

patch('backend/buyer-api/src/main/java/cn/lili/controller/other/PageBuyerController.java', [
  ['public ResultMessage<PageData> getPage(@PathVariable("id") String id) {', 'public ResultMessage<PageDataDetailVO> getPage(@PathVariable("id") String id) {'],
  ['return ResultUtil.data(pageService.getSpecial(id));', 'return ResultUtil.data(PageConvertMapper.INSTANCE.toPageDataDetailVO(pageService.getSpecial(id)));'],
  ['public ResultMessage<PageData> getSpecial(@RequestParam String body) {', 'public ResultMessage<PageDataDetailVO> getSpecial(@RequestParam String body) {'],
  ['return ResultUtil.data(pageData);', 'return ResultUtil.data(PageConvertMapper.INSTANCE.toPageDataDetailVO(pageData));'],
])
