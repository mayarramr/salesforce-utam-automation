package pages;

import java.net.URI;
import java.time.Duration;

import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import utam.core.framework.consumer.UtamLoader;
import utam.global.pageobjects.RecordActionWrapper; // Salesforce's: the popup window
import utam.records.pageobjects.BaseRecordForm;     // Salesforce's: the form in it
import utam.records.pageobjects.RecordLayoutItem;
import utam.flexipage.pageobjects.Tab2;                 // the content of a tab
import utam.global.pageobjects.RecordHomeFlexipage2;    // the account page
import utam.lightning.pageobjects.Button;               // a Lightning button
import utam.lightning.pageobjects.Tabset;
import java.util.List;
import org.openqa.selenium.TimeoutException;
import utam.accounts.pageobjects.RowMenu;               // yours: the dropdown menu
import utam.force.pageobjects.ModalActionContainer;     // the confirmation window's buttons
import utam.force.pageobjects.VirtualAction;            // the arrow
import utam.lightning.pageobjects.Datatable;            // the table
import utam.lists.pageobjects.ListViewRowLevelAction;   // the last cell in a row
import utam.lists.pageobjects.ObjectHome;               // the whole list page

public class NewAccountPage {

    // The end of the New Account address
    private static final String ACCOUNTS = "/lightning/o/Account/list?filterName=__Recent";   // the Accounts page
    private static final String NEW_ACCOUNT = "/lightning/o/Account/new"; // the New Account window

    private final WebDriver driver;
    private final UtamLoader loader;
    private final WebDriverWait wait;

    // Receives Chrome and UTAM from the test
    public NewAccountPage(WebDriver driver, UtamLoader loader) {
        this.driver = driver;
        this.loader = loader;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(60));
        this.wait.ignoring(StaleElementReferenceException.class); // keep trying if the page redraws
    }

    // Opens the Accounts page, then the New Account window
    public NewAccountPage open() {
        goTo(ACCOUNTS);
        waitForNewButton(); // the Accounts page is ready
        goTo(NEW_ACCOUNT);
        return this;
    }

    // Waits until the "New" button is visible on the Accounts page
    private void waitForNewButton() {
        ObjectHome accountsPage = loader.load(ObjectHome.class);
        accountsPage.waitFor(
                () -> accountsPage.getListViewManager().getCommonListInternal().getHeader()
                        .getAuraActionsContainer().getActionLink("New").isVisible(),
                "The New button did not appear");
    }

    // Opens a page in your org, even if the browser is in Setup now
    private void goTo(String path) {
        String url = driver.getCurrentUrl().replace(".my.salesforce-setup.com", ".lightning.force.com");
        driver.get(URI.create(url).resolve(path).toString());
    }

    // Creates an account
    public void create(String accountName) {
        typeNameAndSave(accountName);
        wait.until(ExpectedConditions.urlContains("/lightning/r"));
        wait.until(ExpectedConditions.titleContains(accountName));
    }

    public void editName(String newName) {
        // Open the Details tab
        Tabset tabs = wait.until(d -> loader.load(RecordHomeFlexipage2.class).getTabset());
        wait.until(d -> {
            tabs.getTabBar().clickTab("Details");
            return "Details".equals(tabs.getTabBar().getActiveTabText());
        });
        BaseRecordForm details = wait.until(
                d -> tabs.getActiveTabContent(Tab2.class).getDetailPanel().getBaseRecordForm());

        // Click the pencil and change the name
        findField(details, "Account Name").edit();
        findField(details, "Account Name").getTextInput().setText(newName);

        // Save
        Button save = wait.until(d -> details.getFooter().getActionsRibbon()
                .getActionRendererWithTitle("Save").getHeadlessAction().getLightningButton());
        save.click();
        save.waitForAbsence();

        driver.navigate().refresh(); // proves the name was saved
        wait.until(ExpectedConditions.titleContains(newName));
    }

    // Deletes an account from the Recently Viewed list
    public void delete(String accountName) {
        goTo(ACCOUNTS);
        openRowMenu(accountName);     // click the arrow in its row
        loader.load(RowMenu.class).chooseDelete();     // choose Delete in the menu

        ModalActionContainer confirmation = loader.load(ModalActionContainer.class);
        confirmation.getActionButton("Delete").click(); // confirm
        confirmation.waitForAbsence();                  // the window closes
        wait.until(d -> !isInList(accountName));        // the row disappears
    }

    // Is this account in the list?
    public boolean isInList(String accountName) {
        return findRow(accountName) > 0;
    }

    // Clicks the arrow in the account's row. Returns false if the row isn't there yet
    // Opens the menu in the account's row, clicking again if it doesn't open
    private void openRowMenu(String accountName) {
        wait.until(d -> isInList(accountName)); // the row is there
        new WebDriverWait(driver, Duration.ofSeconds(60))
                .withMessage("The row menu did not open")
                .ignoring(StaleElementReferenceException.class)
                .ignoring(TimeoutException.class)
                .until(d -> {
                    clickRowArrow(findRow(accountName));
                    // give the menu 3 seconds to open
                    return new WebDriverWait(driver, Duration.ofSeconds(3))
                            .until(x -> loader.getDocument().containsObject(RowMenu.class));
                });
    }

    // Clicks the arrow at the end of a row
    private void clickRowArrow(int row) {
        Datatable table = getTable();
        int lastColumn = table.getColumns().size(); // the arrow is in the last column
        ListViewRowLevelAction arrow = table.getInlinedCustomCellBySelectorTypeless(
                row, lastColumn, "lst-list-view-row-level-action", ListViewRowLevelAction.class);

        if (arrow.hasDropdownButton()) {
            arrow.getDropdownButton().getButton().click(); // the simple arrow, before the menu is built
        } else {
            arrow.getAuraActionWrapper().getContainer(VirtualAction.class).clickActionsDropDownTrigger(); // the full one
        }
    }

    // Returns the account's row number, or 0 if it isn't there
    private int findRow(String accountName) {
        List<Datatable.RowsElement> rows = getTable().getRows();
        for (int i = 0; rows != null && i < rows.size(); i++) {
            if (rows.get(i).getText().contains(accountName)) {
                return i + 1; // the table counts rows from 1
            }
        }
        return 0;
    }

    // Goes from the page down to the table inside it
    private Datatable getTable() {
        return loader.load(ObjectHome.class).getListViewManager().getCommonListInternal()
                .getDisplayManager().getDisplay().getDisplayGrid().getDatatable();
    }

    private void typeNameAndSave(String accountName) {
        RecordActionWrapper window = loader.load(RecordActionWrapper.class); // wait for the window
        BaseRecordForm form = wait.until(d -> window.getRecordForm());       // wait for the form

        findField(form, "Account Name").getTextInput().setText(accountName); // replace the name
        form.clickFooterButton("Save");                                      // click Save
        window.waitForAbsence();                                             // the window closes
    }

    // Goes through the form's fields and returns the one with this label
    private RecordLayoutItem findField(BaseRecordForm form, String label) {
        return wait.until(d -> form.getRecordLayout().getAllItems().stream()
                .filter(item -> label.equals(item.getLabelText()))
                .findFirst()
                .orElse(null)); // not there yet: try again
    }
}