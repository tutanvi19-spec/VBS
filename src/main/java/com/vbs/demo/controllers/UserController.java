package com.vbs.demo.controllers;

import com.vbs.demo.dto.DisplayDto;
import com.vbs.demo.dto.LoginDto;
import com.vbs.demo.dto.ProfileDto;
import com.vbs.demo.dto.TransferDto;
import com.vbs.demo.models.History;
import com.vbs.demo.models.Transactions;
import com.vbs.demo.models.User;
import com.vbs.demo.repositories.HistoryRepo;
import com.vbs.demo.repositories.TransactionRepo;
import com.vbs.demo.repositories.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;

@RestController
@CrossOrigin(origins = "*")

public class UserController {
    @Autowired
    UserRepo userRepo;
    @Autowired
    TransactionRepo transactionRepo;
    @Autowired
    HistoryRepo historyRepo;

    @PostMapping("/register")
    public String register(@RequestBody User user) {
        userRepo.save(user);
        return "Registered successfully";
    }

    @PostMapping("/login")

    public String login(@RequestBody LoginDto u) {
        User user = userRepo.findByUsername(u.getUsername());
        if (user == null) {
            return "User not found";
        }
        if (!u.getPassword().equals(user.getPassword())) {
            return "Incorrect Password";
        }
        if (!u.getRole().equals(user.getRole())) {
            return "Incorrect Role";
        }
        return String.valueOf(user.getId());
    }

    @GetMapping("/get-details/{id}")
    public DisplayDto display(@PathVariable int id)
    {
        User user=userRepo.findById(id).orElseThrow(()->new RuntimeException("User not found"));
        DisplayDto displayDto=new DisplayDto();
        displayDto.setUsername(user.getUsername());
        displayDto.setBalance(user.getBalance());
        return displayDto;

    }


    @PostMapping("/transfer")
    public String transfer(@RequestBody TransferDto transferDto)
    {
        User userTo=userRepo.findByUsername(transferDto.getUsername());
        User userFrom=userRepo.findById(transferDto.getId()).orElseThrow(()->new RuntimeException("User not found"));
        if(userTo==null)
        {
            return "User not found";
        }
        if(userTo.getId()==userFrom.getId())
        {
            return "Self Transfer not allowed";
        }
        if(transferDto.getAmount()<1)
        {
            return "Invalid amount";
        }

        double newBalanceFrom=userFrom.getBalance()-transferDto.getAmount();
        if(transferDto.getAmount()>=userFrom.getBalance())
        {
            return "Insufficient Balance";
        }
        double newBalaceTo=userTo.getBalance()+transferDto.getAmount();
        userFrom.setBalance(newBalanceFrom);
        userTo.setBalance(newBalaceTo);
        userRepo.save(userFrom);
        userRepo.save(userTo);

        Transactions t=new Transactions();
        t.setAmount(transferDto.getAmount());
        t.setUserId(transferDto.getId());
        t.setCurrBalance(userFrom.getBalance());
        t.setDescription("Rs."+transferDto.getAmount()+" transferred to "+transferDto.getUsername()+" successfully");
        transactionRepo.save(t);

        Transactions u=new Transactions();
        u.setAmount(transferDto.getAmount());
        u.setUserId(userTo.getId());
        u.setCurrBalance(userTo.getBalance());
        u.setDescription("Rs."+transferDto.getAmount()+" received from "+userFrom.getUsername());
        transactionRepo.save(u);


        return "transferred successfully";
    }

    @PostMapping("/update")
    public String update(@RequestBody ProfileDto profileDto)
    {
        User user=userRepo.findById(profileDto.getId()).orElseThrow(()->new RuntimeException("User not found"));
        if(profileDto.getKey().equalsIgnoreCase("name"))
        {
            if(profileDto.getValue().equalsIgnoreCase(user.getName())) return "Same name not allowed";
            user.setName(profileDto.getValue());
        }
        else if (profileDto.getKey().equalsIgnoreCase("password"))
        {
            if(profileDto.getValue().equals(user.getPassword())) return "Same Password not allowed";
            user.setPassword(profileDto.getValue());
        }
        else if (profileDto.getKey().equalsIgnoreCase("email"))
        {
            if(profileDto.getValue().equals(user.getEmail())) return "Same email not allowed";
            User user2=userRepo.findByEmail(profileDto.getValue());
            if(user2 != null) return "email already exist";
            user.setEmail(profileDto.getValue());
        }

        userRepo.save(user);
        return "Profile Updated Successfully";
    }

    @PostMapping("/add/{adminId}")
    public String add(@RequestBody User user, @PathVariable int adminId)
    {
        History h=new History();
        h.setDescription("Admin "+adminId+" added user "+user.getUsername());
        historyRepo.save(h);
        userRepo.save(user);

        Transactions t=new Transactions();
        t.setAmount(user.getBalance());
        t.setCurrBalance(user.getBalance());
        t.setUserId(user.getId());
        t.setDescription("Rs. "+user.getBalance()+" deposited successfully");
        transactionRepo.save(t);


        return "User added successfully";
    }


    @GetMapping("/users")
    public List<User> getAllUser(@RequestParam String sortBy,@RequestParam String order)
    {
        Sort sort;
        if(order.equalsIgnoreCase("desc"))
        {
            sort=Sort.by(sortBy).descending();
        }
        else {
            sort=Sort.by(sortBy).ascending();
        }
        return userRepo.findAllByRole("customer",sort);
    }

    @GetMapping("/users/{keyword}")
    public List<User> search(@PathVariable String keyword)
    {
        return userRepo.findAllByUsernameContainingIgnoreCaseAndRole(keyword,"customer");
    }

    @DeleteMapping("delete-user/{userId}/admin/{adminId}")
    public String deleteUser(@PathVariable int userId,@PathVariable int adminId)
    {
        User user=userRepo.findById(userId).orElseThrow(()->new RuntimeException("User not found"));
        if(user.getBalance()>0)
        {
            return "Please empty account to delete";
        }
        History h=new History();

        h.setDescription("Admin "+adminId+" deleted user "+user.getUsername());
        historyRepo.save(h);
        userRepo.delete(user);
        return "user deleted successfully";

    }

    @GetMapping("/histories")
    public List<History> history()
    {
        return historyRepo.findAll();
    }


}
