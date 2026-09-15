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
Instructions on the map.

## Plan
### Step 1: Data gathering: campus building locations, CABS stops, coordinates, CABS routes and order of stops along each route.
### Step 2: Build navigation logic without graphic, something like:
  ```
  Origin: Torres House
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
### Step 4: Test with real campus trips

## Implement
Swing Java

## Evaluate
