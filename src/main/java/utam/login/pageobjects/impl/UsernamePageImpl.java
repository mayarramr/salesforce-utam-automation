package utam.login.pageobjects.impl;

import utam.core.framework.base.PageMarker;
import utam.core.framework.base.BaseRootPageObject;
import utam.login.pageobjects.UsernamePage;
import utam.core.framework.base.ElementLocation;
import utam.core.framework.base.ElementMarker;
import utam.core.element.BasicElement;
import utam.core.framework.element.BasePageElement;

/**
 * created from JSON resources/utam/login/usernamePage.utam.json
 *
 * @author UTAM
 */
@PageMarker.Find(css = "body:has(input[type='email'])")
public final class UsernamePageImpl extends BaseRootPageObject implements UsernamePage {

  @ElementMarker.Find(css = "#Login, input[type='submit'], button[type='submit']")
  private ElementLocation loginButton;

  @ElementMarker.Find(css = "input[type='email']")
  private ElementLocation username;

  /**
   * method getUsernameElement
   *
   * @return UsernameElement
   */
  final UsernameElement getUsernameElement() {
    BasicElement root = this.getRootElement();
    return basic(root, this.username).build(UsernameElement.class, UsernameElementImpl.class);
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
   * Types the username and clicks Log In
   *
   * @param usernameText Salesforce username
   */
  @Override
  public final void submitUsername(String usernameText) {
    UsernameElement username0 = this.getUsernameElement();
    username0.waitForVisible();
    username0.clearAndType(usernameText);
    LoginButtonElement loginButton2 = this.getLoginButtonElement();
    loginButton2.click();
  }

  public static class UsernameElementImpl extends BasePageElement implements UsernameElement {}

  public static class LoginButtonElementImpl extends BasePageElement
      implements LoginButtonElement {}
}
