package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.NewAccountPage;

public class AccountTest extends BaseTest {

    @Test
    public void createAccount() {
        String accountName = "Demo Account " + System.currentTimeMillis();
        new NewAccountPage(driver, loader)
                .open()
                .create(accountName);
        Assert.assertTrue(driver.getTitle().contains(accountName));
    }

    @Test
    public void editAccountName() {
        String oldName = "Demo Account " + System.currentTimeMillis();
        String newName = oldName + " Edited";
        NewAccountPage accountPage = new NewAccountPage(driver, loader);
        accountPage.open().create(oldName);
        accountPage.editName(newName);

        Assert.assertTrue(driver.getTitle().contains(newName)); // the new name was saved
    }
    @Test
    public void deleteAccount() {
        String accountName = "Demo Account " + System.currentTimeMillis();

        NewAccountPage accountPage = new NewAccountPage(driver, loader);
        accountPage.open().create(accountName); // make an account to delete
        accountPage.delete(accountName);

        Assert.assertFalse(accountPage.isInList(accountName)); // it's gone
    }
}