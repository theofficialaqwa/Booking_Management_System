------------------------------------------------------------------------
CSC435 Object-Oriented Programming - Java GUI Mini Project
------------------------------------------------------------------------

PROJECT TITLE:
Transylvania's Hotel - Booking Management System

PURPOSE OF PROJECT:
A hotel front-desk system in Java Swing. It books a guest into a room,
prints an itemised receipt, allows the admin to change room rates, and
reports room occupancy and sales. The topic and the arithmetic come from
our CSC099 console project (csc404-group_assignment.cpp); this version
re-writes it with objects and a graphical interface, as the OOP brief asks.

VERSION or DATE:
2.0 - 1 December 2026

AUTHORS:
(put the group members' names and student numbers here)

HOW TO START THIS PROJECT:
BlueJ: open the "Final Project" folder as a project, right-click
MainFrame and choose "void main(String[] args)".

Command line, from this folder:
    javac *.java
    java MainFrame

USER INSTRUCTIONS:
The window has five tabs.

  Home              the hotel information, room grid and occupancy counters.
                    Green = free, red = booked. Hover a room to see its type,
                    rate and floor.
  Check In          type the IC number, name, room type and number of nights.
                    The form validates the input and shows the total price
                    before the booking is made.
  Checkout          pick a guest from the list. The receipt is itemised and the
                    room is freed. Completed sales are kept, so the report does
                    not forget them.
  Admin (CRUD)      the guest list and an edit form to change the price of a
                    room type.
  Summary           occupancy table plus the sales report: current bookings,
                    money collected, total sales, highest and lowest spender,
                    average per sale and the recent completed sales.

File menu:
  Save data         writes the three text files described below.
  Load data         replaces what is on screen with the saved files.
  Exit

CLASSES:
  MainFrame         the JFrame, the JTabbedPane and the menu bar
  HomePanel         module 1 - hotel information and room map
  CheckInPanel      module 2 - the booking form
  CheckOutPanel     module 3 - receipt and payment
  AdminPanel        module 4 - guest list and room price editing (CRUD)
  SummaryPanel      module 5 - occupancy and sales report
  Hotel             the model: arrays of Room, Customer and Sale
  Room              floor, room number, type, price, booked flag
  Customer          IC number, name, room, nights, calcTotal()
  Sale              one completed booking, with the amount frozen at checkout
  jframe            the small pop-up window used for messages
  DataManager       reading and writing the text files

DATA FILES (written in this folder):
  hotel_database.csv   the guests who are staying now. The header and column
                       order are the same as the C++ console version, so the
                       old file loads without any conversion.
  sales_history.csv    the guests who have already checked out.
  hotel_prices.csv     the room rates, so a price edited in the Admin tab is
                       still there after the program restarts.

If the files are missing the program simply starts with an empty hotel; the
first "Save data" creates them. Loading order is prices, then bookings, then
sales, because Customer.calcTotal() is price x nights.

WHY THE SALES FILE EXISTS:
checkout frees the room and removes the customer from the active list. If the
sale were not recorded separately, every guest who left would disappear from
the sales report. Sale copies the amount at that moment, so later price edits
in the Admin tab cannot change money that has already been collected.
