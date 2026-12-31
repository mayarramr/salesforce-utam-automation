# Salesforce UI automation with UTAM

A simple example of testing Salesforce with [UTAM](https://utam.dev), Java, Selenium and TestNG. It logs in, then creates, edits and deletes an Account.

## What is UTAM?

With UTAM, you describe a page in a JSON file, and UTAM generates the Java page object for you. Salesforce also provides ready-made page objects for many of its own pages, so you only write the ones that are missing.

## Project structure

```text
├── pom.xml                       Dependencies and the UTAM compiler
└── src
    ├── main
    │   ├── java/utam             Generated Java (don't edit)
    │   └── resources
    │       ├── compiler.config.json   UTAM compiler settings
    │       └── utam              Your page objects, in JSON
    │           ├── login
    │           └── accounts
    └── test
        ├── java
        │   ├── base              Opens Chrome and logs in
        │   ├── pages             Actions, such as creating an account
        │   └── tests             The tests
        └── resources
            ├── env.properties.example   Template for your login
            └── loader.config.json       UTAM settings for the tests
```

## Run the tests

You need JDK 17 or later, Maven, and a Salesforce **test org**. The tests create real accounts, so don't use production.

1. In `src/test/resources`, copy `env.properties.example` to `env.properties` and add your Salesforce URL, username and password. Git ignores this file, so your login stays private.
2. Generate the page objects:
   ```shell
   mvn compile
   ```
3. Run the tests:
   ```shell
   mvn test
   ```

If Salesforce asks for a verification code, type it in the Chrome window.

## How to use UTAM, step by step

### 1. Describe the page in JSON

Create a file such as [`rowMenu.utam.json`](src/main/resources/utam/accounts/rowMenu.utam.json). List the elements you need and the actions on them:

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

If you put it in a new folder, add that folder to `namespaces` in [`compiler.config.json`](src/main/resources/compiler.config.json).

### 2. Generate the Java

Run `mvn compile`. UTAM creates the `RowMenu` class from `rowMenu.utam.json`.

### 3. Use it in a page class

Load the page object and call its action, as in [`AccountPage.java`](src/test/java/pages/AccountPage.java):

```java
loader.load(RowMenu.class).chooseDelete();
```

Salesforce's own page objects, such as `ObjectHome`, are loaded the same way.

### 4. Write the test

Extend `BaseTest`, which logs in for you, as in [`AccountTest.java`](src/test/java/tests/AccountTest.java):

```java
@Test
public void createAccount() {
    accountPage.open().create(accountName);

    Assert.assertTrue(driver.getTitle().contains(accountName)); // the account page is open
}
```

## Working with shadow DOM

Many Salesforce components hide their HTML inside a **shadow root**, where a normal selector can't find it. To check, right-click the element in Chrome and choose **Inspect**. If you see `#shadow-root` between the component and your element, put the element inside `shadow` in the JSON:

```json
{
  "root": true,
  "selector": { "css": "my-component" },
  "shadow": {
    "elements": [
      { "name": "saveButton", "type": "clickable", "selector": { "css": "button[name='save']" }, "public": true }
    ]
  }
}
```

This is a general example, so replace `my-component` and the button with your own. Salesforce's ready-made page objects already handle shadow DOM for you.

## Learn more

- [UTAM documentation](https://utam.dev)
- [UTAM for Java](https://github.com/salesforce/utam-java)
