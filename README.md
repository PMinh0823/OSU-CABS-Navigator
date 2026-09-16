# OSU-CABS-Navigator
A Java-based point-to-point CABS (campus area bus system) navigation app that helps Ohio State students travel from an origin to a destination using campus bus routes, including walking directions to and from stops.

# DR. PIE

## Define
Problem: The current Ohio State app CABS map shows routes and buses, but it does not guide users from an origin to a destination, lacking point-to-point navigation.
Input: starting location & destination.
Output: which CABS stop to walk to & which bus/route to take & where to get off & where to walk afterward & if walking the whole way is easier.
Limitations: single-route only, no transfers, no current-location feature, manually enter/search origin and destination, no live bus positions, static CABS route data.
Assumptions: all origins and destinations are OSU location.
Tools: Java desktop application, Swing interface, visual map/route display.

## Represent
<img width="7760" height="4400" alt="image" src="https://github.com/user-attachments/assets/b5fba5be-700f-4a02-b8a0-b0cd38305c6e" />


## Plan
### Step 1: Data gathering: campus building locations, CABS stops, coordinates, CABS routes and order of stops along each route.
### Step 2: Build navigation logic without graphic, something like:
  ```
  Origin: Houston House
  Destination: Agricultural Administration
  
  Route:
  1. Walk to Blackburn House stop
  2. Take CC
  3. Get off at Midwest Campus (Westbound) stop
  4. Walk to Agricultural Administration
  ```
### Step 3: Turn it into Swing app:
  Origin input/search box
  Destination input/search box
  Find Route button
  Directions panel
  Map panel

## Implement
Build the navigation logic in Java first, then create the desktop interface using Swing, followed by the visual map display

## Evaluate
Test multiple real OSU trips and verify that the suggested stop, bus route, destination stop, walking segments, and walking-vs-CABS recommendation are reasonable
