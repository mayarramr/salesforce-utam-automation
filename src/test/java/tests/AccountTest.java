package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import pages.AccountPage;

public class AccountTest extends BaseTest {

    private AccountPage accountPage;
    private String accountName;

    @BeforeMethod // runs before each test
    public void prepare() {
        accountPage = new AccountPage(driver, loader);
        accountName = "Demo Account " + System.currentTimeMillis(); // a new name each time
    }

    @Test
    public void createAccount() {
        accountPage.open().create(accountName);

        Assert.assertTrue(driver.getTitle().contains(accountName)); // the account page is open
    }

    @Test
    public void editAccountName() {
        String newName = accountName + " Edited";
        accountPage.open().create(accountName);
        accountPage.editName(newName);

        Assert.assertTrue(driver.getTitle().contains(newName)); // the new name was saved
    }

    @Test
    public void deleteAccount() {
        accountPage.open().create(accountName); // make an account to delete
        accountPage.delete(accountName);

        Assert.assertFalse(accountPage.isInList(accountName)); // it's gone
    }
}
