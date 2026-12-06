import fs from 'node:fs'

// Notice
let n = fs.readFileSync('backend/manager-api/src/main/java/cn/lili/controller/manager/setting/NoticeMessageManagerController.java', 'utf8')
n = n.replace('return ResultUtil.data(noticeMessage);', 'return ResultUtil.data(SystemConvertMapper.INSTANCE.toNoticeMessageVO(noticeMessage));')
fs.writeFileSync('backend/manager-api/src/main/java/cn/lili/controller/manager/setting/NoticeMessageManagerController.java', n, 'utf8')
console.log('  ✓ Notice 模板更新')

// Appointment
const p = 'backend/manager-api/src/main/java/cn/lili/controller/seller/appointment/AppointmentStoreController.java'
let t = fs.readFileSync(p, 'utf8')
t = t.replace(/return ResultUtil\.data\(appointmentService\.pageSystemForms\(\s*UserContext\.getCurrentUser\(\)\.getStoreId\(\), pageNumber, pageSize, formName, status\)\);/,
  'return ResultUtil.data(appointmentService\n                  .pageSystemForms(UserContext.getCurrentUser().getStoreId(), pageNumber, pageSize, formName, status)\n                  .convert(AppointmentConvertMapper.INSTANCE::toAppointmentSystemFormVO));')
t = t.replace(/return ResultUtil\.data\(appointmentService\.listEnabledSystemForms\(\s*UserContext\.getCurrentUser\(\)\.getStoreId\(\)\)\);/,
  'return ResultUtil.data(appointmentService\n                  .listEnabledSystemForms(UserContext.getCurrentUser().getStoreId())\n                  .stream()\n                  .map(AppointmentConvertMapper.INSTANCE::toAppointmentSystemFormVO)\n                  .collect(java.util.stream.Collectors.toList()));')
t = t.replace(/return ResultUtil\.data\(\s*appointmentService\.getSystemForm\(UserContext\.getCurrentUser\(\)\.getStoreId\(\), id\)\);/,
  'return ResultUtil.data(AppointmentConvertMapper.INSTANCE.toAppointmentSystemFormVO(\n                  appointmentService.getSystemForm(UserContext.getCurrentUser().getStoreId(), id)));')
t = t.replace(/return ResultUtil\.data\(\s*appointmentService\.saveSystemForm\(UserContext\.getCurrentUser\(\)\.getStoreId\(\), dto\)\);/,
  'return ResultUtil.data(AppointmentConvertMapper.INSTANCE.toAppointmentSystemFormVO(\n                  appointmentService.saveSystemForm(UserContext.getCurrentUser().getStoreId(), dto)));')
fs.writeFileSync(p, t, 'utf8')
console.log('  ✓ Appointment 系统表单')
