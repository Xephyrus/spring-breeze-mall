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

const D = 'cn.lili.modules.distribution.convert.DistributionConvertMapper'

patch('backend/buyer-api/src/main/java/cn/lili/controller/distribution/DistributionBankCardBuyerController.java', [
  ['public ResultMessage<List<DistributionBankCard>> list() {', 'public ResultMessage<List<DistributionBankCardVO>> list() {'],
  ['return ResultUtil.data(bankCardService.listMyCards());',
   'return ResultUtil.data(bankCardService.listMyCards().stream()\n                  .map(DistributionConvertMapper.INSTANCE::toDistributionBankCardVO)\n                  .collect(java.util.stream.Collectors.toList()));'],
  ['public ResultMessage<DistributionBankCard> add(@Validated @RequestBody DistributionBankCardAddDTO dto) {', 'public ResultMessage<DistributionBankCardVO> add(\n              @Validated @RequestBody DistributionBankCardAddDTO dto) {'],
  ['return ResultUtil.data(bankCardService.addCard(dto));',
   'return ResultUtil.data(DistributionConvertMapper.INSTANCE.toDistributionBankCardVO(\n                  bankCardService.addCard(dto)));'],
], [D, 'cn.lili.modules.distribution.entity.vos.DistributionBankCardVO'])

patch('backend/manager-api/src/main/java/cn/lili/controller/manager/distribution/DistributionGradeManagerController.java', [
  ['public ResultMessage<List<DistributionGrade>> list() {', 'public ResultMessage<List<DistributionGradeVO>> list() {'],
  ['return ResultUtil.data(distributionGradeService.listGrades());',
   'return ResultUtil.data(distributionGradeService.listGrades().stream()\n                  .map(DistributionConvertMapper.INSTANCE::toDistributionGradeVO)\n                  .collect(java.util.stream.Collectors.toList()));'],
], [D, 'cn.lili.modules.distribution.entity.vos.DistributionGradeVO'])

patch('backend/manager-api/src/main/java/cn/lili/controller/manager/distribution/DistributionMemberImportManagerController.java', [
  ['public ResultMessage<DistributionImportBatch> importExcel(@RequestPart("file") MultipartFile file) {', 'public ResultMessage<DistributionImportBatchVO> importExcel(\n              @RequestPart("file") MultipartFile file) {'],
  ['return ResultUtil.data(memberImportService.importExcel(file));',
   'return ResultUtil.data(DistributionConvertMapper.INSTANCE.toDistributionImportBatchVO(\n                  memberImportService.importExcel(file)));'],
  ['public ResultMessage<IPage<DistributionImportBatch>> pageBatches(PageVO page) {', 'public ResultMessage<IPage<DistributionImportBatchVO>> pageBatches(PageVO page) {'],
  ['return ResultUtil.data(memberImportService.pageBatches(page));',
   'return ResultUtil.data(memberImportService\n                  .pageBatches(page)\n                  .convert(DistributionConvertMapper.INSTANCE::toDistributionImportBatchVO));'],
  ['public ResultMessage<IPage<DistributionImportItem>> pageItems(', 'public ResultMessage<IPage<DistributionImportItemVO>> pageItems('],
  ['return ResultUtil.data(memberImportService.pageItems(batchId, status, page));',
   'return ResultUtil.data(memberImportService\n                  .pageItems(batchId, status, page)\n                  .convert(DistributionConvertMapper.INSTANCE::toDistributionImportItemVO));'],
], [D, 'cn.lili.modules.distribution.entity.vos.DistributionImportBatchVO', 'cn.lili.modules.distribution.entity.vos.DistributionImportItemVO'])

patch('backend/buyer-api/src/main/java/cn/lili/controller/distribution/DistributionBuyerController.java', [
  ['public ResultMessage<DistributionRecruitApplication> recruitApply(', 'public ResultMessage<DistributionRecruitApplicationVO> recruitApply('],
  ['return ResultUtil.data(recruitService.submitApplication(applyDTO));',
   'return ResultUtil.data(DistributionConvertMapper.INSTANCE.toDistributionRecruitApplicationVO(\n                  recruitService.submitApplication(applyDTO)));'],
], [D, 'cn.lili.modules.distribution.entity.vos.DistributionRecruitApplicationVO'])
