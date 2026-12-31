package utam.login.pageobjects.impl;

import utam.core.framework.base.PageMarker;
import utam.core.framework.base.BaseRootPageObject;
import utam.login.pageobjects.VerifyCodePage;
import utam.core.framework.base.ElementLocation;
import utam.core.framework.base.ElementMarker;
import utam.core.element.BasicElement;
import utam.core.framework.element.BasePageElement;

/**
 * created from JSON resources/utam/login/verifyCodePage.utam.json
 *
 * @author UTAM
 */
@PageMarker.Find(css = "body:has(#emc, #smc, #tc)")
public final class VerifyCodePageImpl extends BaseRootPageObject implements VerifyCodePage {

  @ElementMarker.Find(css = "#emc, #smc, #tc")
  private ElementLocation codeInput;

  @ElementMarker.Find(css = "#save")
  private ElementLocation verifyButton;

  /**
   * method getCodeInput
   *
   * @return CodeInputElement
   */
  @Override
  public final CodeInputElement getCodeInput() {
    BasicElement root = this.getRootElement();
    return basic(root, this.codeInput).build(CodeInputElement.class, CodeInputElementImpl.class);
  }

  /**
   * method getVerifyButton
   *
   * @return VerifyButtonElement
   */
  @Override
  public final VerifyButtonElement getVerifyButton() {
    BasicElement root = this.getRootElement();
    return basic(root, this.verifyButton)
        .build(VerifyButtonElement.class, VerifyButtonElementImpl.class);
  }

  public static class CodeInputElementImpl extends BasePageElement implements CodeInputElement {}

  public static class VerifyButtonElementImpl extends BasePageElement
      implements VerifyButtonElement {}
}
