Feature: Dynamic Waits

  Background:
    Given user is on Dynamic Waits page

  @smoke
  Scenario: Delayed element appears
    When user triggers delayed element
    Then delayed result should appear

  @regression
  Scenario: Spinner finishes and content appears
    When user loads content with spinner
    Then spinner content should be displayed

  @regression
  Scenario: Armed button can be submitted
    When user arms and submits button
    Then submit success message should be displayed

  @regression
  Scenario: Race element text is readable
    When user reads the race element text
    Then race element should be visible