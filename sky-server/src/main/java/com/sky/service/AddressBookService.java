package com.sky.service;

import com.sky.entity.AddressBook;

import java.util.List;

public interface AddressBookService {
    /**
     * 新增地址
     * @param addressBook
     */
    void addAddress(AddressBook addressBook);

    /**
     * 查询当前登录用户的所有地址信息
     * @return
     */
    List<AddressBook> getAddressBook();

    /**
     * 查询默认地址
     * @return
     */
    AddressBook getAddressBookDefault();

    /**
     * 根据id查询地址
     * @param id
     * @return
     */
    AddressBook GetAddressBookById(Long id);

    /**
     * 根据id修改地址
     * @param addressBook
     */
    void UpdateAddressBookById(AddressBook addressBook);

    /**
     * 根据id删除地址
     * @param id
     */
    void DeleteAddressBookById(Long id);

    /**
     * 根据id修改默认地址
     * @param id
     */
    void updateAddressBookDefault(Long id);
}
