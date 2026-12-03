# User Story 3 UI Plans

**Designer**: Bradley Goralczyk

**Tester**: Jakub Niedzielski

**Figma Link**: https://www.figma.com/design/Sj6rAJbA8swr6eaFbDbiXi/3.1-Project---ECE-354?node-id=1-2695

## User Story

As a bodybuilder following a cutting or bulking plan, I want a warning when my logged calories are more than 20% below my lower daily target or above my upper daily target so that I can correct course for future days.

## Acceptance Criterion

Given my lower and upper daily targets are 1,800 and 2,200 kcal, when my logged total is below 1,440 kcal or above 2,640 kcal, a warning is displayed. No warning is displayed at those exact boundaries. Setting either bound to 0 disables warnings for that side.

## Screen 1 - Food Tracker Menu With List

Shows today's meals with names, timestamps, calories, protein, carbohydrates, and fats. New items can be added, and a warning appears when calories are strictly below 80% of the lower target or above 120% of the upper target.

![Food Tracker Menu With List](hifi/screen-1-food-tracker-menu-with-list.png)

## Screen 2 - Food Tracker Submenu Add New Item

Accepts user data for and photograph of a new meal.  An existing meal can be cloned (TODO).

![Submenu Add New Item](hifi/screen-2-food-tracker-submenu-add-new-item.png)

## Screen 3 - Placeholder Settings Page

A placeholder screen where either calorie target can be unset with the sentinel value 0. This will be relocated to a proper settings page in the future (TODO).

![Placeholder Settings Page](hifi/screen-3-placeholder-settings-page.png)
