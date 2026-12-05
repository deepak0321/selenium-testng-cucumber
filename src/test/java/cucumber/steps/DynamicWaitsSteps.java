package cucumber.steps;

import cucumber.context.TestContext;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;
import pages.DynamicWaitsPage;
import pages.HomePage;

public class DynamicWaitsSteps {

    private final TestContext context;

    public DynamicWaitsSteps(TestContext context) {
        this.context = context;
    }

    @Given("user is on Dynamic Waits page")
    public void user_is_on_dynamic_waits_page() {
        HomePage home = context.getPageObjectManager().getHomePage();
        Assert.assertTrue(home.isPageLoaded(), "Home page did not load");
        DynamicWaitsPage dynamicWaitsPage = home.goToPracticePage().goToDynamicWaits();
        context.getPageObjectManager().setDynamicWaitsPage(dynamicWaitsPage);
        Assert.assertTrue(dynamicWaitsPage.isPageLoaded(), "Dynamic Waits page did not load");
    }

    @When("user triggers delayed element")
    public void user_triggers_delayed_element() {
        context.getPageObjectManager().getDynamicWaitsPage().triggerDelayedElement();
    }

    @Then("delayed result should appear")
    public void delayed_result_should_appear() {
        Assert.assertTrue(context.getPageObjectManager().getDynamicWaitsPage().isDelayedResultDisplayed(), "Delayed result never appeared");
    }

    @When("user loads content with spinner")
    public void user_loads_content_with_spinner() {
        context.getPageObjectManager().getDynamicWaitsPage().loadContentWithSpinner();
    }

    @Then("spinner content should be displayed")
    public void spinner_content_should_be_displayed() {
        Assert.assertTrue(context.getPageObjectManager().getDynamicWaitsPage().isSpinnerContentDisplayed(), "Content did not appear after spinner");
    }

    @When("user arms and submits button")
    public void user_arms_and_submits_button() {
        context.getPageObjectManager().getDynamicWaitsPage().armAndSubmit();
        context.setSubmitText(context.getPageObjectManager().getDynamicWaitsPage().submitSuccessText());
    }

    @Then("submit success message should be displayed")
    public void submit_success_message_should_be_displayed() {
        Assert.assertTrue(context.getSubmitText().contains("Submit clicked after wait"), "Unexpected submit text: " + context.getSubmitText());
    }

    @When("user reads the race element text")
    public void user_reads_the_race_element_text() {
        context.setRaceText(context.getPageObjectManager().getDynamicWaitsPage().getRaceElementText());
    }

    @Then("race element should be visible")
    public void race_element_should_be_visible() {
        Assert.assertTrue(context.getRaceText().contains("Race element visible"), "Unexpected race element text: " + context.getRaceText());
    }
}