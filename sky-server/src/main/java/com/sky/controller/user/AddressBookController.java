package com.sky.controller.user;

import com.sky.entity.AddressBook;
import com.sky.result.Result;
import com.sky.service.AddressBookService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/user/addressBook")
@Slf4j
public class AddressBookController {
    @Autowired
    private AddressBookService addressBookService;

    /**
     * 新增地址
     * @param addressBook
     * @return
     */
    @PostMapping
    public Result addAddress(@RequestBody AddressBook addressBook) {
        log.info("新增地址:addressBook = {}", addressBook);
        addressBookService.addAddress(addressBook);
        return Result.success();
    }

    /**
     * 查询当前登录用户的所有地址信息
     * @return
     */
    @GetMapping("/list")
    public Result getAddressBook() {
        log.info("查询当前登录用户的所有地址信息");
        List<AddressBook> addressBookList = addressBookService.getAddressBook();
        return Result.success(addressBookList);
    }

    /**
     * 查询默认地址
     * @return
     */
    @GetMapping("/default")
    public Result getAddressBookDefault(){
        log.info("查询默认地址");
        AddressBook addressBook = addressBookService.getAddressBookDefault();
        return Result.success(addressBook);
    }

    /**
     * 根据id修改地址
     * @param addressBook
     * @return
     */
    @PutMapping
    public Result updateAddressBookById(@RequestBody AddressBook addressBook) {
        log.info("根据id修改地址:addressBook = {}", addressBook);
        addressBookService.UpdateAddressBookById(addressBook);
        return Result.success();
    }

    /**
     * 根据id查询地址
     * @param id
     * @return
     */
    @GetMapping("/{id}")
    public Result getAddressBookById(@PathVariable Long id) {
        log.info("根据id查询地址:id = {}", id);
        AddressBook addressBook = addressBookService.GetAddressBookById(id);
        return Result.success(addressBook);
    }

    /**
     * 根据id删除地址
     * @param id
     * @return
     */
    @DeleteMapping
    public Result deleteAddressBookById(Long id) {
        log.info("根据id删除地址:id = {}", id);
        addressBookService.DeleteAddressBookById(id);
        return Result.success();
    }

    /**
     * 根据id修改默认地址
     * @param addressBook
     * @return
     */
    @PutMapping("/default")
    public Result updateAddressBookDefault(@RequestBody AddressBook addressBook) {
        log.info("根据id修改默认地址:id = {}", addressBook.getId());
        addressBookService.updateAddressBookDefault(addressBook.getId());
        return Result.success();
    }
}
