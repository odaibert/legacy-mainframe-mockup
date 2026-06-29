package com.example.legacy.web;

import java.math.BigDecimal;
import java.sql.SQLException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.legacy.db.AccountDao;

/** Db2 subsystem: list and insert ACCOUNTS via the SQLJ-style DAO. */
@Controller
@RequestMapping("/db")
public class AccountController {

    private final AccountDao accountDao;

    @Autowired
    public AccountController(AccountDao accountDao) {
        this.accountDao = accountDao;
    }

    @GetMapping
    public String list(Model model) {
        try {
            model.addAttribute("accounts", accountDao.findAll());
        } catch (SQLException e) {
            model.addAttribute("error", "Db2 query failed: " + e.getMessage());
        }
        return "accounts";
    }

    @PostMapping
    public String add(@RequestParam String owner,
                      @RequestParam String balance,
                      Model model) {
        try {
            accountDao.insert(owner, new BigDecimal(balance.trim()));
        } catch (NumberFormatException e) {
            model.addAttribute("error", "Balance must be numeric, e.g. 1234.56");
            return list(model);
        } catch (SQLException e) {
            model.addAttribute("error", "Db2 insert failed: " + e.getMessage());
            return list(model);
        }
        return "redirect:/db";
    }
}
