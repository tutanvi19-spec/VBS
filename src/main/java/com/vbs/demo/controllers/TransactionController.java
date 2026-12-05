package com.vbs.demo.controllers;

import com.vbs.demo.dto.TransactionDto;
import com.vbs.demo.models.Transactions;
import com.vbs.demo.models.User;
import com.vbs.demo.repositories.TransactionRepo;
import com.vbs.demo.repositories.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins="*")
@RestController
public class TransactionController {

    @Autowired
    TransactionRepo transactionRepo;
    @Autowired
    UserRepo userRepo;
    @PostMapping("/deposit")
    public String deposit(@RequestBody TransactionDto obj)
    {
        User user=userRepo.findById(obj.getId()).orElseThrow(()->new RuntimeException("User not found"));
        double newBalance=obj.getAmount()+ user.getBalance();
        user.setBalance(newBalance);
        userRepo.save(user);

        Transactions t=new Transactions();
        t.setAmount(obj.getAmount());
        t.setCurrBalance(newBalance);
        t.setUserId(obj.getId());
        t.setDescription("Rs. "+obj.getAmount()+" deposited successfully");
        transactionRepo.save(t);
        return "Deposit succssfully";
    }
    @PostMapping("/withdraw")
    public String withdraw(@RequestBody TransactionDto obj)
    {
        User user=userRepo.findById(obj.getId()).orElseThrow(()->new RuntimeException("User not found"));
        double newBalance=+ user.getBalance()-obj.getAmount();
        if(newBalance<0)
        {
            return "Insufficient Balance";
        }
        user.setBalance(newBalance);
        userRepo.save(user);

        Transactions t=new Transactions();
        t.setAmount(obj.getAmount());
        t.setCurrBalance(newBalance);
        t.setUserId(obj.getId());
        t.setDescription("Rs. "+obj.getAmount()+ "withdrawal successful");
        transactionRepo.save(t);
        return "Withdrawal successful";
    }
    @GetMapping("/passbook/{id}")
    public List<Transactions> getPassbook(@PathVariable int id)
    {
        return transactionRepo.findAllByUserId(id);
    }
}
