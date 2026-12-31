# Salesforce UI automation with UTAM

A small, working example of testing Salesforce Lightning with [UTAM](https://utam.dev) (UI Test Automation Model), Java, Selenium and TestNG.

It logs in to a Salesforce org, then creates, renames and deletes an Account. Use it to learn how a UTAM project is laid out and how to build your own, step by step.

## Contents

- [How UTAM works](#how-utam-works)
- [Run this project](#run-this-project)
- [Project structure](#project-structure)
- [Build it step by step](#build-it-step-by-step)
- [Add your own page object](#add-your-own-page-object)
- [Troubleshooting](#troubleshooting)

## How UTAM works

In plain Selenium, you write page objects by hand in Java. In UTAM, you describe a page in a **JSON file**, and the UTAM compiler generates the Java page object for you.

```text
rowMenu.utam.json  ──UTAM compiler──▶  RowMenu.java + RowMenuImpl.java  ──▶  your test
   (you write)                              (generated)                   (you write)
```

This suits Salesforce for two reasons:

- **Salesforce publishes its own page objects.** The `salesforce-pageobjects` library covers many standard Lightning components, such as lists, record forms and buttons. You only write JSON for what it doesn't cover.
- **UTAM handles shadow DOM.** Lightning components can hide their HTML inside shadow roots, which ordinary selectors can't reach.

This project uses both kinds of page object:

| Page object | Comes from | Used for |
|---|---|---|
| `UsernamePage`, `PasswordPage`, `VerifyCodePage` | This project | Logging in |
| `RowMenu` | This project | The menu at the end of a list row |
| `ObjectHome`, `RecordActionWrapper`, `BaseRecordForm` and others | Salesforce | The list, the New window and the form |

## Run this project

### You need

- JDK 17 or later
- Maven, or an IDE that includes it, such as IntelliJ IDEA
- Internet access, to download the dependencies
- A Salesforce **test org**, such as a sandbox or Developer Edition, with Lightning Experience and permission to create, edit and delete Accounts

> **Don't use a production org.** The tests create real Account records, and only `deleteAccount` removes its own.

### 1. Add your Salesforce login

Copy the example file:

```powershell
Copy-Item src/test/resources/env.properties.example src/test/resources/env.properties
```

Then fill in `env.properties`:

```properties
dev.url=https://your-domain.my.salesforce.com
dev.username=your.username@example.com
dev.password=your-password
```

Git ignores `env.properties`. Never commit it.

### 2. Generate the page objects and compile

Run this from the folder that contains `pom.xml`:

```powershell
mvn compile
```

### 3. Run the tests

All tests:

```powershell
mvn test
```

One test:

```powershell
mvn test "-Dtest=AccountTest#createAccount"
```

In IntelliJ IDEA, you can instead open `AccountTest` and click the green arrow beside a test.

### 4. Enter the verification code, if asked

If Salesforce asks for a code, type the 6 digits in the Chrome window. The test waits up to 3 minutes, then clicks **Verify** for you.

Chrome stays open after the tests so you can look at the result. To close it automatically, uncomment `tearDown()` in `BaseTest.java`.

## Project structure

```text
├── pom.xml                              Dependencies, and the UTAM compiler step
├── .mvn/jvm.config                      Java options for Maven
└── src
    ├── main
    │   ├── java
    │   │   ├── com/demo/Main.java       IDE sample, not used by the tests
    │   │   └── utam/…/pageobjects/      GENERATED Java, don't edit
    │   │       └── impl/                GENERATED implementations, don't edit
    │   └── resources
    │       ├── compiler.config.json     Settings for the UTAM compiler
    │       ├── pageObjectManifest.json  GENERATED list of page objects
    │       └── utam                     The page objects you write
    │           ├── login
    │           │   ├── usernamePage.utam.json
    │           │   ├── passwordPage.utam.json
    │           │   └── verifyCodePage.utam.json
    │           └── accounts
    │               └── rowMenu.utam.json
    └── test
        ├── java
        │   ├── base/BaseTest.java         Opens Chrome, sets up UTAM, logs in
        │   ├── pages/NewAccountPage.java  Account actions: create, edit, delete
        │   └── tests/AccountTest.java     The tests
        └── resources
            ├── env.properties.example     Template for your login
            └── loader.config.json         Settings for UTAM at run time
```

Each layer has one job:

| Layer | Answers |
|---|---|
| `*.utam.json` | Where is the element, and what can I do with it? |
| `pages/` | How does a user complete a task, such as creating an account? |
| `tests/` | Did the task give the right result? |
| `base/` | What must happen before any test can start? |

## Build it step by step

These are the steps to build a project like this from scratch.

### Step 1: Add the dependencies

In [`pom.xml`](pom.xml):

| Dependency | Version | Purpose |
|---|---|---|
| `utam-core` | 4.0.8 | Runs UTAM page objects |
| `salesforce-pageobjects` | 12.0.0 | Salesforce's ready-made page objects |
| `selenium-java` | 4.21.0 | Controls the browser |
| `testng` | 7.11.0 | Runs the tests |

### Step 2: Run the UTAM compiler during the build

Also in `pom.xml`, `exec-maven-plugin` runs `utam.compiler.EntryPoint` in the `generate-sources` phase. That comes before Java is compiled, so the generated classes are ready when your code needs them.

### Step 3: Configure the compiler

[`compiler.config.json`](src/main/resources/compiler.config.json) tells the compiler where to read and write:

```json
{
  "module": "demo",
  "pageObjectsRootDir": "/src/main/resources/utam",
  "pageObjectsFilesMask": "(.*)\\.utam\\.json$",
  "pageObjectsOutputDir": "/src/main/java",
  "resourcesOutputDir": "/src/main/resources",
  "unitTestsOutputDir": "/src/test/java",
  "unitTestsRunner": "NONE",
  "namespaces": [
    { "typeMatch": "utam-login", "pathMatch": ".*/login" },
    { "typeMatch": "utam-accounts", "pathMatch": ".*/accounts" }
  ]
}
```

- `pageObjectsRootDir` and `pageObjectsFilesMask` say which JSON files to compile.
- `pageObjectsOutputDir` says where the Java goes.
- `namespaces` links each folder to a package. **Every new folder needs an entry here.**

### Step 4: Describe a page in JSON

This is [`rowMenu.utam.json`](src/main/resources/utam/accounts/rowMenu.utam.json), the menu that opens from the arrow in a list row:

```json
{
  "description": "The menu that opens from the arrow at the end of a list row",
  "root": true,
  "selector": { "css": ".actionMenu.popupTargetContainer:has(a[title='Delete'])" },
  "elements": [
    { "name": "deleteItem", "type": "clickable", "selector": { "css": "a[title='Delete']" } }
  ],
  "methods": [
    {
      "name": "chooseDelete",
      "description": "Waits for the menu to open and clicks Delete",
      "compose": [
        { "element": "deleteItem", "apply": "waitForVisible" },
        { "element": "deleteItem", "apply": "click" }
      ]
    }
  ]
}
```

| Key | Meaning |
|---|---|
| `root` | `true` means a test can load this page object directly |
| `selector` | How to find the page object, or an element inside it |
| `elements` | The parts you need |
| `type` | What an element can do: `clickable` can be clicked, `editable` can be typed into |
| `public` | `true` generates a getter, such as `getCodeInput()`, for use in tests |
| `methods` | Actions, built from steps |
| `compose` | The steps, run in order |
| `args` | Values passed in by the test, such as the username |
| `returnAll` and `filter` | Find every match, then keep the ones that meet a condition |

See `usernamePage.utam.json` for `args` and `filter`, and `verifyCodePage.utam.json` for `public`.

### Step 5: Generate the Java

Run `mvn compile`. File paths and names map to Java like this:

| You write | You get |
|---|---|
| `utam/accounts/rowMenu.utam.json` | `utam.accounts.pageobjects.RowMenu` |
| Method `chooseDelete` | `void chooseDelete()` |
| Public element `codeInput` | `getCodeInput()` |

Don't edit the generated Java, because the next build overwrites it. Change the JSON instead.

### Step 6: Set up the loader

`UtamLoader` creates page objects in your tests. [`BaseTest.java`](src/test/java/base/BaseTest.java) connects it to Chrome:

```java
UtamLoaderConfig config = new UtamLoaderConfigImpl("loader.config.json");
config.setExplicitTimeout(Duration.ofSeconds(60)); // wait up to 60s for a page
config.setImplicitTimeout(Duration.ZERO);          // no hidden waiting on each search
loader = new UtamLoaderImpl(config, driver);
```

[`loader.config.json`](src/test/resources/loader.config.json) names a file inside Salesforce's library:

```json
{ "injectionConfigs": ["ui-global-components.config.json"] }
```

Some Salesforce page objects, such as `RecordHomeFlexipage2`, are only interfaces. That file tells UTAM which implementation to use.

### Step 7: Use a page object

Load it, then call its methods:

```java
loader.load(RowMenu.class).chooseDelete();
```

Salesforce's page objects work the same way. You usually start at a root object and go down one level at a time, following the page's structure:

```java
loader.load(ObjectHome.class)       // the whole list page
      .getListViewManager()
      .getCommonListInternal()
      .getHeader();                 // the top of the list
```

### Step 8: Wait for what you need

Lightning keeps drawing after the URL and title have changed. So wait for the element you need, not for the URL or title. This is from [`NewAccountPage.java`](src/test/java/pages/NewAccountPage.java):

```java
ObjectHome accountsPage = loader.load(ObjectHome.class);
accountsPage.waitFor(
        () -> accountsPage.getListViewManager().getCommonListInternal().getHeader()
                .getAuraActionsContainer().getActionLink("New").isVisible(),
        "The New button did not appear");
```

| Method | Waits until |
|---|---|
| `waitForVisible()` | The element is displayed |
| `waitForAbsence()` | The element is gone, such as a closed window |
| `waitFor(condition, message)` | Your own condition is true |

### Step 9: Write the test

Keep selectors and waits out of the test, so it reads like the task itself:

```java
public class AccountTest extends BaseTest {

    @Test
    public void createAccount() {
        String accountName = "Demo Account " + System.currentTimeMillis();
        new NewAccountPage(driver, loader)
                .open()
                .create(accountName);
        Assert.assertTrue(driver.getTitle().contains(accountName));
    }
}
```

Extending `BaseTest` gives the test a browser that is already logged in. The timestamp gives each account a unique name.

## Add your own page object

1. **Check Salesforce's library first.** In your IDE, search the `salesforce-pageobjects` library for the component, or browse [utam.dev](https://utam.dev). In the browser's developer tools, a tag such as `lst-object-home` is a good clue: here it leads to `ObjectHome`.
2. **If it isn't there, create the JSON**, for example `src/main/resources/utam/contacts/contactCard.utam.json`.
3. **For a new folder, add a namespace** to `compiler.config.json`:
   ```json
   { "typeMatch": "utam-contacts", "pathMatch": ".*/contacts" }
   ```
4. **Run `mvn compile`** and check that `ContactCard.java` was generated.
5. **Load it** in a class in `pages/`, and give that class a method named after the user's task.
6. **Write the test** in `tests/`.

For steady selectors, prefer attributes with a meaning, such as `title`, `name` or `type`, or a component's tag name. Avoid generated IDs and long chains of CSS classes.

## Troubleshooting

| Problem | What to check |
|---|---|
| `Can't find bundle for base name env` | `src/test/resources/env.properties` is missing. See [Add your Salesforce login](#1-add-your-salesforce-login). |
| A page object class can't be found | Run `mvn compile`, and check that its folder has a `namespaces` entry. |
| Login stops at the username | This project expects the username and password on **separate** screens. If your org shows both on one screen, adapt `login()` in `BaseTest.java` and the login JSON files. |
| `The New button did not appear` | Check that the user can create Accounts. Some orgs may draw the button with the newer actions ribbon. If yours does, use `getActionsRibbon()` instead of `getAuraActionsContainer()`. |
| UTAM can't find elements in a newer Chrome | `BaseTest.java` asks for Chrome 157 because Chrome 158 and later caused shadow DOM problems in this project. Keep that setting unless you have tested a newer version. |
| A label isn't found | The tests look for English labels, such as "New", "Save" and "Account Name". Set the Salesforce user's language to English. |

## Learn more

- [UTAM documentation](https://utam.dev)
- [UTAM for Java on GitHub](https://github.com/salesforce/utam-java)
