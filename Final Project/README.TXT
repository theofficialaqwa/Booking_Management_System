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
  Check In          type the IC number, name, room type and number of nights,
                    then choose Member (10% off) or Non-member. The form
                    validates the input and shows the subtotal, the discount and
                    the payable total before the booking is made.
  Checkout          type the guest's IC number and press Search (or Enter). The
                    receipt for that guest appears, and only then do Preview,
                    Save receipt as PDF and "Check Out and Pay" become usable.
                    The room is freed on payment and the sale is kept, so the
                    report does not forget it.
  Admin (CRUD)      the guest list and an edit form to change the price of a
                    room type.
  Summary           occupancy table plus the sales report: current bookings,
                    money collected, total sales, highest and lowest spender,
                    average per sale and the recent completed sales. The
                    "Room type" filter narrows the whole report to one type, and
                    "Save report as PDF" writes what is on screen to a file.

Saving happens by itself: every check-in, checkout and price change writes the
three text files immediately, and closing the window saves once more. The File
menu can still be used by hand:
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
  Customer          (abstract) IC number, name, room, nights, subtotal(),
                    discount(), calcTotal()
  Member            extends Customer - 10% discount
  NonMember         extends Customer - no discount
  Sale              one completed booking, with the amount frozen at checkout
  jframe            the small pop-up window used for messages
  DataManager       reading and writing the text files
  PdfWriter         writes a receipt or a report as a PDF file

DATA FILES (written in this folder):
  hotel_database.csv   the guests who are staying now. The header and column
                       order are the same as the C++ console version, so the
                       old file loads without any conversion.
  sales_history.csv    the guests who have already checked out, including
                       whether each one was a Member or a Non-member.
  hotel_prices.csv     the room rates, so a price edited in the Admin tab is
                       still there after the program restarts.

If the files are missing the program simply starts with an empty hotel; the
first "Save data" creates them. Loading order is prices, then bookings, then
sales, because Customer.calcTotal() is price x nights.

INHERITANCE AND POLYMORPHISM:
Customer is an abstract class holding everything both kinds of guest share.
Member and NonMember extend it and add no fields at all - they only answer two
questions: discountRate() and getCustomerType(). calcTotal() is written once in
Customer as subtotal - discount, and it calls discountRate(), so the same call
gives RM216 for a member and RM240 for a walk-in on the same room. Hotel keeps
them in one Customer[] array and never checks which one it has; the JVM decides
at run time. The check-in form's price estimate goes through the same method, so
the estimate and the real booking can never disagree.

HOW THE FILES ARE WRITTEN:
Each file is written to name.csv.tmp first and then renamed over the real file.
FileWriter alone empties the real file the moment it opens it, so a crash halfway
through a save would leave a half-written file with the old data already gone.
With the rename, a file is either the old version or the new one, never half of
each. Values containing a comma are quoted, so a name like "Aqwa, Jr." cannot
shift the columns after it.

PRINTING AND PDF:
There is no print dialog, because the machine at the presentation may not have a
printer set up. Instead the two output screens write a real PDF file: PdfWriter
builds the file itself (header, objects, xref table, Courier text, page breaks,
"Page x of y"), so no outside library has to be installed. A PDF is plain text
with a fixed structure, which is why this needs no jar file.

WHY CHECKOUT ASKS FOR THE IC NUMBER FIRST:
With 36 rooms the list of checked-in guests gets crowded, and the cashier
already knows who is standing at the desk. So the tab asks for the 12-digit IC
number, validates it, and only loads the one matching booking. A wrong length,
letters, or an IC that is not checked in are each refused with their own
message, and the three action buttons stay disabled until a real guest is found.

WHY THE SALES FILE EXISTS:
checkout frees the room and removes the customer from the active list. If the
sale were not recorded separately, every guest who left would disappear from
the sales report. Sale copies the amount at that moment, so later price edits
in the Admin tab cannot change money that has already been collected.
