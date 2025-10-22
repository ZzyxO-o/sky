package com.sky.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.sky.constant.MessageConstant;
import com.sky.constant.PasswordConstant;
import com.sky.constant.StatusConstant;
import com.sky.context.BaseContext;
import com.sky.dto.EmployeeDTO;
import com.sky.dto.EmployeeLoginDTO;
import com.sky.dto.EmployeePageQueryDTO;
import com.sky.entity.Employee;
import com.sky.exception.AccountLockedException;
import com.sky.exception.AccountNotFoundException;
import com.sky.exception.PasswordErrorException;
import com.sky.mapper.EmployeeMapper;
import com.sky.result.PageResult;
import com.sky.service.EmployeeService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.time.LocalDateTime;

@Service
public class EmployeeServiceImpl implements EmployeeService {

    @Autowired
    private EmployeeMapper employeeMapper;

    /**
     * 员工登录
     *
     * @param employeeLoginDTO
     * @return
     */
    public Employee login(EmployeeLoginDTO employeeLoginDTO) {
        String username = employeeLoginDTO.getUsername();
        String password = employeeLoginDTO.getPassword();

        //1、根据用户名查询数据库中的数据
        Employee employee = employeeMapper.getByUsername(username);

        //2、处理各种异常情况（用户名不存在、密码不对、账号被锁定）
        if (employee == null) {
            //账号不存在
            throw new AccountNotFoundException(MessageConstant.ACCOUNT_NOT_FOUND);
        }

        //密码比对
        // 对前端传过来的明文密码进行md5加密处理
        password = DigestUtils.md5DigestAsHex(password.getBytes());
        if (!password.equals(employee.getPassword())) {
            //密码错误
            throw new PasswordErrorException(MessageConstant.PASSWORD_ERROR);
        }

        if (employee.getStatus() == StatusConstant.DISABLE) {
            //账号被锁定
            throw new AccountLockedException(MessageConstant.ACCOUNT_LOCKED);
        }

        //3、返回实体对象
        return employee;
    }

    /**
     * 新增员工
     * @param employeeDTO
     */
    @Override
    public void addEmployee(EmployeeDTO employeeDTO) {
        //EmployeeDTO没有全部的属性对应数据库所有字段,所以用Employee
        Employee employee = new Employee();
        //调用BeanUtils工具类可以将employeeDTO中的属性复制到employee中
        BeanUtils.copyProperties(employeeDTO, employee);
        //补充缺失的属性值
        //密码使用密码常量并使用md5加密
        employee.setPassword(DigestUtils.md5DigestAsHex(PasswordConstant.DEFAULT_PASSWORD.getBytes()));
        //状态默认为启用
        employee.setStatus(StatusConstant.ENABLE);
        //使用公共字段自动填充逻辑
//        //创建时间
//        employee.setCreateTime(LocalDateTime.now());
//        //修改时间
//        employee.setUpdateTime(LocalDateTime.now());
//        //创建者 从Threadlocal中获取员工id
//        employee.setCreateUser(BaseContext.getCurrentId());
//        //修改者
//        employee.setUpdateUser(BaseContext.getCurrentId());
        //调用mapper
        employeeMapper.addEmployee(employee);
    }

    /**
     * 员工分页查询--用上分页插件PageHelper
     * @param employeePageQueryDTO
     * @return
     */
    @Override
    public PageResult getEmployeePageQuery(EmployeePageQueryDTO employeePageQueryDTO) {
        //配置分页参数
        PageHelper.startPage(employeePageQueryDTO.getPage(), employeePageQueryDTO.getPageSize());
        //调用mapper查询方法 强转返回类型为Page
        Page<Employee> page = employeeMapper.getEmployeePageQuery(employeePageQueryDTO.getName());
        //封装PageResult对象并返回
        return new PageResult(page.getTotal(), page.getResult());
    }

    /**
     * 修改员工启用禁用状态
     * @param status
     * @param id
     */
    @Override
    public void updateEmployeeStatus(Integer status, Long id) {
        //补充信息
        Employee employee = Employee.builder()
                .id(id)
                .status(status)
                //公共字段
//                .updateTime(LocalDateTime.now())
//                .updateUser(BaseContext.getCurrentId())
                .build();
        //调用mapper层
        employeeMapper.updateEmployeeStatus(employee);
    }

    /**
     * 根据id查询员工信息
     * @param id
     * @return
     */
    @Override
    public Employee getEmployeeById(Long id) {
        return employeeMapper.getEmployeeById(id);
    }

    /**
     * 修改员工信息
     * @param employeeDTO
     */
    @Override
    public void updateEmployee(EmployeeDTO employeeDTO) {
        //拷贝属性值
        BeanUtils.copyProperties(employeeDTO, employeeDTO);
        //补充信息
        Employee employee = Employee.builder()
                .id(employeeDTO.getId())
                //公共字段
//                .updateTime(LocalDateTime.now())
//                .updateUser(BaseContext.getCurrentId())
                .build();
        //调用mapper层
        employeeMapper.updateEmployee(employee);
    }

}
