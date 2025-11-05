package csu.web.mypetstore.service;

import csu.web.mypetstore.domain.Account;
import csu.web.mypetstore.persistance.AccountDao;
import csu.web.mypetstore.persistance.impl.AccountDaoImpl;

public class AccountService {
    private AccountDao accountDao;

    public AccountService() {
        this.accountDao = new AccountDaoImpl();
    }

    public Account getAccount(String username) {
        return accountDao.getAccountByUsername(username);
    }

    public Account getAccount(String username, String password) {
        Account account = new Account();
        account.setUsername(username);
        account.setPassword(password);
        return accountDao.getAccountByUsernameAndPassword(account);
    }

    public boolean insertAccount(Account account) {
        try {
            accountDao.insertAccount(account);
            accountDao.insertProfile(account);
            accountDao.insertSignon(account);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateAccount(Account account) {
        try {
            accountDao.updateAccount(account);
            accountDao.updateProfile(account);

            // 只有当密码不为空时才更新密码
            if (account.getPassword() != null && !account.getPassword().trim().isEmpty()) {
                accountDao.updateSignon(account);
            }
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean isUsernameExist(String username) {
        Account account = accountDao.getAccountByUsername(username);
        return account != null;
    }
}
