package utam.login.pageobjects.impl;

import utam.login.pageobjects.PasswordPage;
import utam.core.framework.base.PageMarker;
import utam.core.framework.base.BaseRootPageObject;
import utam.core.framework.base.ElementLocation;
import utam.core.framework.base.ElementMarker;
import utam.core.element.BasicElement;
import utam.core.framework.element.BasePageElement;

/**
 * created from JSON resources/utam/login/passwordPage.utam.json
 *
 * @author UTAM
 */
@PageMarker.Find(css = "body:has(input[type='password'])")
public final class PasswordPageImpl extends BaseRootPageObject implements PasswordPage {

  @ElementMarker.Find(css = "input[type='password']")
  private ElementLocation password;

  @ElementMarker.Find(css = "#Login, input[type='submit'], button[type='submit']")
  private ElementLocation loginButton;

  /**
   * method getPasswordElement
   *
   * @return PasswordElement
   */
  final PasswordElement getPasswordElement() {
    BasicElement root = this.getRootElement();
    return basic(root, this.password).build(PasswordElement.class, PasswordElementImpl.class);
  }

  /**
   * method getLoginButtonElement
   *
   * @return LoginButtonElement
   */
  final LoginButtonElement getLoginButtonElement() {
    BasicElement root = this.getRootElement();
    return basic(root, this.loginButton)
        .build(
            LoginButtonElement.class,
            LoginButtonElementImpl.class,
            elm -> Boolean.TRUE.equals(elm.isVisible()));
  }

  /**
   * Types the password and clicks Log In
   *
   * @param passwordText Salesforce password
   */
  @Override
  public final void submitPassword(String passwordText) {
    PasswordElement password0 = this.getPasswordElement();
    password0.waitForVisible();
    password0.clearAndType(passwordText);
    LoginButtonElement loginButton2 = this.getLoginButtonElement();
    loginButton2.click();
  }

  public static class PasswordElementImpl extends BasePageElement implements PasswordElement {}

  public static class LoginButtonElementImpl extends BasePageElement
      implements LoginButtonElement {}
}
