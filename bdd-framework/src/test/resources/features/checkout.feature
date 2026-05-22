@checkout
Feature: Checkout flow
  As a logged-in customer
  I want to add items and check out
  So that I can complete my purchase

  # The @api-login tag triggers the API/cookie-injection login in Hooks.
  # NOTE the difference: in login.feature we test the login form itself,
  # so we use UI login. Here login is just a precondition, so we skip it.
  # This is the pattern that saves ~3 seconds × N scenarios.

  @smoke @regression @api-login
  Scenario: End-to-end checkout with single item
    Given I am on the inventory page
    When I add "sauce-labs-backpack" to the cart
    And I open the cart
    And I proceed to checkout
    And I fill checkout details "Test" "User" "500001"
    And I click continue
    And I click finish
    Then I should see the order confirmation "Thank you for your order!"

  @regression @api-login
  Scenario: Cart count reflects added items
    Given I am on the inventory page
    When I add "sauce-labs-backpack" to the cart
    And I add "sauce-labs-bike-light" to the cart
    Then the cart count should be 2
