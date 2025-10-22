package com.sky.service.impl;

import com.sky.constant.DefaultConstant;
import com.sky.constant.MessageConstant;
import com.sky.context.BaseContext;
import com.sky.entity.AddressBook;
import com.sky.mapper.AddressBookMapper;
import com.sky.service.AddressBookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AddressBookServiceImpl implements AddressBookService {
    @Autowired
    private AddressBookMapper addressBookMapper;

    /**
     * 新增地址
     * @param addressBook
     */
    @Override
    public void addAddress(AddressBook addressBook) {
        //1.补充信息
        addressBook.setUserId(BaseContext.getCurrentId());
        //1.1判断有没有地址信息
        List<AddressBook> addressBookList = addressBookMapper.selectAddressBookByUserId(addressBook.getUserId());
        if (addressBookList.size() > 0) {
            //1.1.1有其他地址信息
            addressBook.setIsDefault(DefaultConstant.No);
        }else {
            //1.1.2没有其他地址信息,将首次传入的地址信息作为默认地址信息
            addressBook.setIsDefault(DefaultConstant.YES);
        }
        //调用mapper
        addressBookMapper.insertAddress(addressBook);
    }

    /**
     * 查询当前登录用户的所有地址信息
     * @return
     */
    @Override
    public List<AddressBook> getAddressBook() {
        Long userId = BaseContext.getCurrentId();
        List<AddressBook> addressBook = addressBookMapper.selectAddressBookByUserId(userId);
        return addressBook;
    }

    /**
     * 查询默认地址
     * @return
     */
    @Override
    public AddressBook getAddressBookDefault() {
        Long userId = BaseContext.getCurrentId();
        AddressBook addressBook = addressBookMapper.selectAddressBookDefaultByUserId(userId);
        return addressBook;
    }

    /**
     * 根据id查询地址
     * @param id
     * @return
     */
    @Override
    public AddressBook GetAddressBookById(Long id) {
        return addressBookMapper.selectAddressBookById(id);
    }

    /**
     * 根据id修改地址
     * @param addressBook
     */
    @Override
    public void UpdateAddressBookById(AddressBook addressBook) {
        //补充信息
        Long userId = BaseContext.getCurrentId();
        addressBook.setUserId(userId);
        //根据id查询默认地址
        AddressBook addressBook1 = addressBookMapper.selectAddressBookDefaultByUserId(userId);
        if (addressBook1.getId().equals(addressBook.getId())) {
            addressBook.setIsDefault(DefaultConstant.YES);
        }else {
            addressBook.setIsDefault(DefaultConstant.No);
        }
        addressBookMapper.UpdateAddressBookById(addressBook);
    }

    /**
     * 根据id删除地址
     * @param id
     */
    @Override
    public void DeleteAddressBookById(Long id) {
        //判断是否为默认地址
        Long userId = BaseContext.getCurrentId();
        AddressBook addressBook = addressBookMapper.selectAddressBookDefaultByUserId(userId);
        if (addressBook.getId().equals(id)) {
            //先删除该地址
            addressBookMapper.DeleteAddressBookById(id);
            //查询该用户剩余地址
            List<AddressBook> addressBookList = addressBookMapper.selectAddressBookByUserId(userId);
            //判断是否有地址
            if (addressBookList.size() > 0) {
                addressBookList.get(0).setIsDefault(DefaultConstant.YES);
                //将默认地址自动给查出的第一个地址
                addressBookMapper.UpdateAddressBookById(addressBookList.get(0));
            }
        }else {
            addressBookMapper.DeleteAddressBookById(id);
        }
    }

    /**
     * 根据id修改默认地址
     * @param id
     */
    @Override
    public void updateAddressBookDefault(Long id) {
        //将原来的默认地址取消
        Long userId = BaseContext.getCurrentId();
        AddressBook addressBook = addressBookMapper.selectAddressBookDefaultByUserId(userId);
        addressBookMapper.updateAddressBookDefault(addressBook.getId(), DefaultConstant.No);
        //添加新的默认地址
        addressBookMapper.updateAddressBookDefault(id, DefaultConstant.YES);
    }
}
