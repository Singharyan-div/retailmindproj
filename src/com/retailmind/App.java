package com.retailmind;

import com.retailmind.model.*;
import com.retailmind.dsa.multiway.*;
import com.retailmind.dsa.graphs.*;
import com.retailmind.dsa.shortestpath.*;
import com.retailmind.dsa.sorting.*;
import com.retailmind.dsa.greedy_dp.*;
import com.retailmind.util.CSVHelper;

import java.util.*;

public class App {
    private static Scanner scanner = new Scanner(System.in);

    // Dynamic Lists loaded from CSV
    private static List<Product> productList = new ArrayList<>();
    private static List<Supplier> supplierList = new ArrayList<>();
    private static List<Transaction> transactionList = new ArrayList<>();
    private static List<Promotion> promotionList = new ArrayList<>();
    private static List<FractionalKnapsack.Item> shelfItems = new ArrayList<>();
    private static List<Knapsack01.StockItem> truckItems = new ArrayList<>();
    
    // DSA Data Structures
    private static BTree productBTree = new BTree(); // B-Tree index for ID-based product database
    private static BPlusTree productBPlus = new BPlusTree(); // B+ Tree for pricing range queries
    private static SegmentTree hourlySalesTree;
    private static FenwickTree revenueFenwick;
    private static Graph distributionGraph;

    private static final String[] nodeNames = {
        "Supplier Alpha",     // 0
        "Supplier Beta",      // 1
        "Central Warehouse",  // 2
        "North Retail Store", // 3
        "East Retail Store",  // 4
        "Flagship Outlet"     // 5
    };

    public static void main(String[] args) {
        initializeData();

        while (true) {
            printHeader("RETAILMIND - SMART RETAIL INVENTORY & SALES ANALYTICS SYSTEM");
            System.out.println("1. Product Indexing & Inventory Lookup (B-Tree)");
            System.out.println("2. Sales Aggregations & Pricing Range Queries (B+ Tree, Segment Tree, Fenwick Tree)");
            System.out.println("3. Supplier Logistics Network Connectivity (Graph, BFS, DFS, Kruskal MST)");
            System.out.println("4. Delivery Route Dispatch Optimization (Dijkstra, Bellman-Ford, Floyd-Warshall)");
            System.out.println("5. Sales Reporting & Data Ranking (Merge, Counting, Heap Sort)");
            System.out.println("6. Campaign Scheduling & Shelf Space Decisions (Activity Selection, Knapsacks)");
            System.out.println("7. Run Integrated End-to-End Retail Simulator");
            System.out.println("8. Exit Application");
            System.out.print("\nEnter your choice (1-8): ");

            int choice = readIntInput();
            if (choice == 8) {
                System.out.println("\nThank you for using RetailMind. Data is saved in the 'data/' folder. Goodbye!");
                break;
            }
            handleChoice(choice);
        }
    }

    private static void initializeData() {
        // 1. Load Products & Transactions from CSV
        productList = CSVHelper.loadProducts();
        transactionList = CSVHelper.loadTransactions();

        // Index products into B-Tree and B+ Tree
        for (Product p : productList) {
            productBTree.insert(p.getId(), p);
            productBPlus.insert(p.getPrice(), p);
        }

        // 2. Suppliers
        supplierList.add(new Supplier(0, "Supplier Alpha"));
        supplierList.add(new Supplier(1, "Supplier Beta"));

        // 3. Setup Segment Tree for Hourly Sales (24 Hours)
        int[] hourlySales = new int[24];
        for (Transaction t : transactionList) {
            int hr = t.getHour() % 24;
            hourlySales[hr] += t.getQuantity();
        }
        hourlySalesTree = new SegmentTree(hourlySales);

        // 4. Setup Fenwick Tree for Daily Cumulative Revenues (last 30 days)
        revenueFenwick = new FenwickTree(30);
        for (Transaction t : transactionList) {
            int day = (t.getId() % 30) + 1;
            revenueFenwick.update(day, t.getRevenue());
        }

        // 5. Graph Network initialization
        distributionGraph = new Graph(6); 
        distributionGraph.addEdge(0, 2, 12.0); // Supplier Alpha -> Warehouse
        distributionGraph.addEdge(1, 2, 18.0); // Supplier Beta -> Warehouse
        distributionGraph.addEdge(2, 3, 5.0);  // Warehouse -> North Store
        distributionGraph.addEdge(2, 4, 8.0);  // Warehouse -> East Store
        distributionGraph.addEdge(3, 5, 4.0);  // North Store -> Flagship Outlet
        distributionGraph.addEdge(4, 5, 2.0);  // East Store -> Flagship Outlet

        // 6. Promotions scheduling (Activity Selection)
        promotionList.add(new Promotion("Early Bird Boost", 8, 11, 200.0));
        promotionList.add(new Promotion("Lunch Flash Sale", 12, 14, 400.0));
        promotionList.add(new Promotion("Afternoon Clearance", 13, 16, 300.0));
        promotionList.add(new Promotion("Evening BOGO Deal", 17, 20, 600.0));
        promotionList.add(new Promotion("Night Owl Madness", 19, 22, 500.0));

        // 7. Bulk items on shelves (Fractional Knapsack)
        shelfItems.clear();
        shelfItems.add(new FractionalKnapsack.Item("Organic Coffee Beans", 120, 10)); // $12/kg
        shelfItems.add(new FractionalKnapsack.Item("Premium Basmati Rice", 60, 15));  // $4/kg
        shelfItems.add(new FractionalKnapsack.Item("Raw Cane Sugar", 40, 20));        // $2/kg
        shelfItems.add(new FractionalKnapsack.Item("Spiced Tea Leaves", 90, 5));      // $18/kg

        // 8. Discrete stock load (0/1 Knapsack)
        truckItems.clear();
        for (Product p : productList) {
            int weight = p.getId() == 101 ? 15 : (p.getId() == 102 ? 10 : 5);
            double profitVal = p.getPrice() * 0.3 * p.getStockLevel(); // mock profit 30% of total price
            truckItems.add(new Knapsack01.StockItem(p, weight, profitVal));
        }
    }

    private static void handleChoice(int choice) {
        switch (choice) {
            case 1:
                runTreesModule();
                break;
            case 2:
                runMultiwayModule();
                break;
            case 3:
                runGraphsModule();
                break;
            case 4:
                runShortestPathModule();
                break;
            case 5:
                runSortingModule();
                break;
            case 6:
                runGreedyDPModule();
                break;
            case 7:
                runIntegratedSimulator();
                break;
            default:
                System.out.println("Invalid option. Please choose between 1 and 8.");
        }
        pressEnterToContinue();
    }

    // --- Module 1: B-Tree lookup & additions ---
    private static void runTreesModule() {
        printHeader("MODULE 1: PRODUCT INDEXING & INVENTORY LOOKUP");
        System.out.println("1. Lookup Product by ID using B-Tree Index");
        System.out.println("2. Add New Product (Persist to CSV & B-Tree / B+ Tree)");
        System.out.print("\nSelect sub-option (1-2): ");
        int sub = readIntInput();

        if (sub == 1) {
            System.out.print("Enter ProductID to search: ");
            int id = readIntInput();
            Product found = productBTree.search(id);
            if (found != null) {
                System.out.println("\n[SUCCESS] B-Tree Index found product: " + found);
            } else {
                System.out.println("\n[ERROR] Product with ID " + id + " not found in B-Tree index.");
            }
        } else if (sub == 2) {
            System.out.print("Enter New Product ID: ");
            int id = readIntInput();
            if (productBTree.search(id) != null) {
                System.out.println("[ERROR] Product ID already exists!");
                return;
            }
            scanner.nextLine(); // clear buffer
            System.out.print("Enter Product Name: ");
            String name = scanner.nextLine();
            System.out.print("Enter Product Price: $");
            double price = readDoubleInput();
            scanner.nextLine(); // clear buffer
            System.out.print("Enter Category: ");
            String cat = scanner.nextLine();
            System.out.print("Enter Initial Stock Level: ");
            int stock = readIntInput();

            Product newProd = new Product(id, name, price, cat, stock, 0);
            
            // Add to in-memory list and B-Tree / B+ Tree indexes
            productList.add(newProd);
            productBTree.insert(id, newProd);
            productBPlus.insert(price, newProd);

            // Persist changes to CSV file
            CSVHelper.saveProducts(productList);

            System.out.println("\n[SUCCESS] Product added, indexed in B-Tree, and persisted to CSV!");
            System.out.println(newProd);
        }
    }

    // --- Module 2: Range Queries & Aggregations ---
    private static void runMultiwayModule() {
        printHeader("MODULE 2: MULTIWAY TREES & RANGE QUERY STRUCTURES");
        System.out.println("1. Query Product Price Range using B+ Tree");
        System.out.println("2. Analyze Hourly Sales Volume using Segment Tree");
        System.out.println("3. Cumulative Revenue Analytics using Fenwick Tree");
        System.out.print("\nSelect sub-option (1-3): ");
        int sub = readIntInput();

        if (sub == 1) {
            System.out.print("Enter minimum price: $");
            double min = readDoubleInput();
            System.out.print("Enter maximum price: $");
            double max = readDoubleInput();

            List<Product> results = productBPlus.rangeQuery(min, max);
            System.out.printf("\nProducts found in price range [$%.2f - $%.2f] using B+ Tree:\n", min, max);
            if (results.isEmpty()) {
                System.out.println("No products found in this range.");
            } else {
                for (Product p : results) {
                    System.out.println(" - " + p.getName() + ": $" + p.getPrice() + " (Category: " + p.getCategory() + ")");
                }
            }
        } else if (sub == 2) {
            System.out.print("Enter Start Hour (0-23): ");
            int start = readIntInput();
            System.out.print("Enter End Hour (0-23): ");
            int end = readIntInput();

            if (start < 0 || end > 23 || start > end) {
                System.out.println("[ERROR] Invalid hours. Must be between 0 and 23, and Start <= End.");
            } else {
                int totalSales = hourlySalesTree.query(start, end);
                System.out.printf("\n[RESULT] Total sales from hour %d:00 to %d:00 using Segment Tree: %d units\n", start, end, totalSales);

                System.out.print("\nDo you want to update sales for an hour? (y/n): ");
                String ans = scanner.next();
                if (ans.equalsIgnoreCase("y")) {
                    System.out.print("Enter hour to update (0-23): ");
                    int hr = readIntInput();
                    System.out.print("Enter new sales volume: ");
                    int vol = readIntInput();
                    if (hr >= 0 && hr <= 23) {
                        hourlySalesTree.update(hr, vol);
                        System.out.printf("[SUCCESS] Updated hour %d:00. New range sum is: %d units\n",
                                hr, hourlySalesTree.query(start, end));
                    }
                }
            }
        } else if (sub == 3) {
            System.out.print("Enter day limit (1-30) to see cumulative revenue from Day 1: ");
            int limit = readIntInput();

            if (limit < 1 || limit > 30) {
                System.out.println("[ERROR] Day must be between 1 and 30.");
            } else {
                double cumRev = revenueFenwick.query(limit);
                System.out.printf("\n[RESULT] Cumulative revenue from Day 1 to Day %d using Fenwick Tree: $%.2f\n", limit, cumRev);

                System.out.print("\nDo you want to record a new transaction sale? (y/n): ");
                String ans = scanner.next();
                if (ans.equalsIgnoreCase("y")) {
                    System.out.print("Enter Product ID sold: ");
                    int prodId = readIntInput();
                    Product p = productBTree.search(prodId);
                    if (p == null) {
                        System.out.println("[ERROR] Product not found.");
                        return;
                    }
                    System.out.print("Enter quantity sold: ");
                    int qty = readIntInput();
                    if (p.getStockLevel() < qty) {
                        System.out.println("[ERROR] Insufficient stock! Available: " + p.getStockLevel());
                        return;
                    }
                    
                    double rev = p.getPrice() * qty;
                    p.setStockLevel(p.getStockLevel() - qty);
                    p.setPopularity(p.getPopularity() + qty);

                    // Create new transaction
                    int txId = transactionList.size() + 1;
                    Transaction t = new Transaction(txId, prodId, qty, rev, 12);
                    transactionList.add(t);

                    // Update data structures
                    int day = (txId % 30) + 1;
                    revenueFenwick.update(day, rev);
                    hourlySalesTree.update(12, qty);

                    // Save back to CSV files
                    CSVHelper.saveProducts(productList);
                    CSVHelper.saveTransactions(transactionList);

                    System.out.printf("[SUCCESS] Recorded sale! Revenue: $%.2f. Saved to transactions.csv\n", rev);
                }
            }
        }
    }

    // --- Module 3: Graph Networks ---
    private static void runGraphsModule() {
        printHeader("MODULE 3: GRAPH ALGORITHMS FOR SUPPLY NETWORKS");
        System.out.println("1. Display Supplier Network Layout");
        System.out.println("2. BFS Connectivity Check (Is store reachable from supplier?)");
        System.out.println("3. DFS Cycle Detection (Verify acyclic shipping dependencies)");
        System.out.println("4. Minimum Spanning Tree (MST) for optimal network footprint");
        System.out.print("\nSelect sub-option (1-4): ");
        int sub = readIntInput();

        if (sub == 1) {
            System.out.println("\nSupplier-Warehouse-Store Connectivity Graph:");
            for (int i = 0; i < distributionGraph.getNumVertices(); i++) {
                System.out.print("Location: [" + i + "] " + nodeNames[i] + " connects to: ");
                List<Graph.Edge> edges = distributionGraph.getAdjList().get(i);
                if (edges.isEmpty()) {
                    System.out.print("None (terminal outlet)");
                } else {
                    for (Graph.Edge e : edges) {
                        System.out.printf("%s (cost: %.1f), ", nodeNames[e.dest], e.weight);
                    }
                }
                System.out.println();
            }
        } else if (sub == 2) {
            printGraphNodes();
            System.out.print("Enter Source Node ID (0-5): ");
            int src = readIntInput();
            System.out.print("Enter Destination Node ID (0-5): ");
            int dest = readIntInput();

            if (isValidNode(src) && isValidNode(dest)) {
                boolean connected = BFS.isConnected(distributionGraph, src, dest);
                if (connected) {
                    System.out.printf("\n[SUCCESS] Path EXISTS between %s and %s.\n", nodeNames[src], nodeNames[dest]);
                } else {
                    System.out.printf("\n[WARNING] Path DOES NOT exist between %s and %s.\n", nodeNames[src], nodeNames[dest]);
                }
            }
        } else if (sub == 3) {
            System.out.println("\nChecking for circular dependencies in the shipping network...");
            boolean cycle = DFS.hasCycle(distributionGraph);
            System.out.println("Current status: " + (cycle ? "CYCLE DETECTED (Alert! Cyclic dependencies found)" : "NO CYCLES DETECTED (Safe topology)"));

            System.out.print("\nWould you like to temporarily inject a cyclic connection (e.g. North Store -> Central Warehouse)? (y/n): ");
            String ans = scanner.next();
            if (ans.equalsIgnoreCase("y")) {
                Graph cyclicGraph = new Graph(6);
                for (Graph.Edge e : distributionGraph.getAllEdges()) {
                    cyclicGraph.addEdge(e.src, e.dest, e.weight);
                }
                cyclicGraph.addEdge(3, 2, 1.0); // Create cycle: 2 -> 3 -> 2
                System.out.println("[INFO] Injected link from North Retail Store (3) -> Central Warehouse (2).");
                boolean newCycle = DFS.hasCycle(cyclicGraph);
                System.out.println("New cycle check status: " + (newCycle ? "CYCLE DETECTED (Alert triggered!)" : "NO CYCLES"));
            }
        } else if (sub == 4) {
            System.out.println("\nRunning Kruskal's MST to connect all network nodes with minimal layout cost...");
            Graph undirected = new Graph(6);
            for (Graph.Edge e : distributionGraph.getAllEdges()) {
                undirected.addEdge(e.src, e.dest, e.weight);
                undirected.addEdge(e.dest, e.src, e.weight); // undirected
            }
            List<Graph.Edge> mst = MST.getKruskalMST(undirected);
            double totalWeight = 0;
            System.out.println("\nOptimal cost infrastructure backbone layout:");
            for (Graph.Edge e : mst) {
                System.out.printf(" - Connect %s <--> %s (Distance/Cost: %.1f km)\n", nodeNames[e.src], nodeNames[e.dest], e.weight);
                totalWeight += e.weight;
            }
            System.out.printf("Total Minimised Logistics Footprint: %.1f km\n", totalWeight);
        }
    }

    // --- Module 4: Shortest Paths ---
    private static void runShortestPathModule() {
        printHeader("MODULE 4: SHORTEST PATH OPTIMIZATION");
        System.out.println("1. Dijkstra: Fastest Delivery Route");
        System.out.println("2. Bellman-Ford: Transport with Rebates & Cycle Checks");
        System.out.println("3. Floyd-Warshall: Multi-Store Distance Grid");
        System.out.print("\nSelect sub-option (1-3): ");
        int sub = readIntInput();

        if (sub == 1) {
            printGraphNodes();
            System.out.print("Enter Source Node (0-5): ");
            int src = readIntInput();
            if (isValidNode(src)) {
                Dijkstra.PathResult res = Dijkstra.findShortestPaths(distributionGraph, src);
                System.out.printf("\nShortest path solutions from %s:\n", nodeNames[src]);
                for (int i = 0; i < 6; i++) {
                    if (res.dist[i] == Double.MAX_VALUE) {
                        System.out.printf(" - To %s: Unreachable\n", nodeNames[i]);
                    } else {
                        System.out.printf(" - To %s: Distance = %.1f km, Path = %s\n", 
                                nodeNames[i], res.dist[i], formatPath(res.getPath(i)));
                    }
                }
            }
        } else if (sub == 2) {
            Graph costGraph = new Graph(6);
            for (Graph.Edge e : distributionGraph.getAllEdges()) {
                costGraph.addEdge(e.src, e.dest, e.weight);
            }
            costGraph.addEdge(2, 4, -3.0); 
            System.out.println("[INFO] Injected discount edge: Central Warehouse (2) -> East Retail Store (4) with weight -3.0");

            BellmanFord.Result res = BellmanFord.findShortestPaths(costGraph, 0);
            System.out.println("Bellman-Ford negative cycle detected? " + res.hasNegativeCycle);
            System.out.println("Shortest distances from Supplier Alpha (0):");
            for (int i = 0; i < 6; i++) {
                System.out.printf(" - To %s: Cost = %.1f\n", nodeNames[i], res.dist[i]);
            }
        } else if (sub == 3) {
            System.out.println("\nComputing all-pairs shortest paths using Floyd-Warshall...");
            double[][] dist = FloydWarshall.findAllPairsShortestPaths(distributionGraph);

            System.out.println("\nAll-Pairs Logistics Matrix (in km):");
            System.out.print("             ");
            for (int i = 0; i < 6; i++) {
                System.out.printf("Node %-2d ", i);
            }
            System.out.println();
            for (int i = 0; i < 6; i++) {
                System.out.printf("Node %d (%-3s) ", i, nodeNames[i].substring(0, 3));
                for (int j = 0; j < 6; j++) {
                    if (dist[i][j] == Double.MAX_VALUE) {
                        System.out.print("  INF   ");
                    } else {
                        System.out.printf("%7.1f ", dist[i][j]);
                    }
                }
                System.out.println();
            }
        }
    }

    // --- Module 5: Sorting ---
    private static void runSortingModule() {
        printHeader("MODULE 5: ADVANCED SORTING & DATA RANKING");
        System.out.println("1. Sort Transaction Ledger by Revenue using Merge Sort");
        System.out.println("2. Rank Product Sales Frequency using Counting Sort (Optimal for counts)");
        System.out.println("3. Rank Products by Price using Heap Sort (Highest / Lowest Price)");
        System.out.print("\nSelect sub-option (1-3): ");
        int sub = readIntInput();

        if (sub == 1) {
            List<Transaction> tempTx = new ArrayList<>(transactionList);
            MergeSort.sort(tempTx);
            System.out.println("\nSorted Ledger (Revenue Descending):");
            for (Transaction t : tempTx) {
                System.out.println(" - " + t);
            }
        } else if (sub == 2) {
            List<Product> tempProducts = new ArrayList<>(productList);
            CountingSort.sort(tempProducts);
            System.out.println("\nProduct Sales Frequency (Popularity) Ranking via Counting Sort:");
            for (int i = 0; i < tempProducts.size(); i++) {
                Product p = tempProducts.get(i);
                System.out.printf(" Rank %d: %s | Sales Frequency: %d units\n", (i + 1), p.getName(), p.getPopularity());
            }
        } else if (sub == 3) {
            System.out.println("\nSelect Heap Sort Order:");
            System.out.println("1. Highest Price First (Descending)");
            System.out.println("2. Lowest Price First (Ascending)");
            System.out.print("Select order (1-2): ");
            int ord = readIntInput();
            boolean asc = (ord == 2);

            List<Product> tempProducts = new ArrayList<>(productList);
            HeapSort.sort(tempProducts, asc);

            System.out.printf("\nProducts Ranked by Price using Heap Sort (%s):\n", asc ? "Lowest First" : "Highest First");
            for (Product p : tempProducts) {
                System.out.printf(" - %s: $%.2f (Popularity: %d)\n", p.getName(), p.getPrice(), p.getPopularity());
            }
        }
    }

    // --- Module 6: Optimal Greedy & DP ---
    private static void runGreedyDPModule() {
        printHeader("MODULE 6: CAMPAIGN SCHEDULING & SHELF SPACE DECISIONS");
        System.out.println("1. Maximize Display Promotions (Optimal Activity Selection)");
        System.out.println("2. Display Shelf Space Utilization (Optimal Fractional Knapsack)");
        System.out.println("3. Warehouse Load Stocking Optimization (Optimal DP 0/1 Knapsack)");
        System.out.print("\nSelect sub-option (1-3): ");
        int sub = readIntInput();

        if (sub == 1) {
            List<Promotion> selected = ActivitySelection.selectMaxPromotions(promotionList);
            System.out.println("\n[RESULT] Scheduled Promotions (Max non-overlapping promotions scheduled):");
            double totalProfit = 0;
            for (Promotion p : selected) {
                System.out.println(" - " + p);
                totalProfit += p.getExpectedProfit();
            }
            System.out.printf("Total Scheduled Promotion Profit: $%.2f\n", totalProfit);
        } else if (sub == 2) {
            System.out.println("\nShelf Space capacity limit: 25.0 kg.");
            FractionalKnapsack.KnapsackResult res = FractionalKnapsack.optimizeShelfSpace(shelfItems, 25.0);
            System.out.println("\n[RESULT] Optimal shelf allocation optimization details:");
            for (String detail : res.details) {
                System.out.println(" - " + detail);
            }
            System.out.printf("Total optimized shelf profit value: $%.2f\n", res.totalValue);
        } else if (sub == 3) {
            System.out.println("\nDelivery truck weight capacity limit: 20 kg.");
            Knapsack01.StockingResult res = Knapsack01.optimizeStocking(truckItems, 20);
            System.out.printf("\n[RESULT] Optimal Stocking load complete. Max Profit margin: $%.2f\n", res.maxProfit);
            System.out.println("Items selected to load:");
            for (Product p : res.selectedProducts) {
                System.out.println(" - " + p.getName() + " (Stock level: " + p.getStockLevel() + ")");
            }
        }
    }

    // --- Module 7: Integrated Simulator Walkthrough ---
    private static void runIntegratedSimulator() {
        printHeader("RETAILMIND INTEGRATED WORKFLOW SIMULATOR");
        System.out.println("[SIMULATOR] Starting integrated flow...\n");

        // Step 1: B-Tree Lookup
        System.out.println("STEP 1: Checking product availability for 'Pro Smartphone' (ID: 102) using database B-Tree index...");
        Product prod = productBTree.search(102);
        if (prod == null) {
            System.out.println("Product not found. Exiting simulator.");
            return;
        }
        System.out.printf(" -> Found: %s. Stock level: %d, Sales Frequency: %d\n", prod.getName(), prod.getStockLevel(), prod.getPopularity());

        // Step 2: Supply connectivity check
        System.out.println("\nSTEP 2: Verifying supply connectivity from 'Supplier Alpha' (0) to 'North Retail Store' (3) via BFS...");
        boolean connected = BFS.isConnected(distributionGraph, 0, 3);
        System.out.println(" -> Reachable? " + (connected ? "YES" : "NO"));

        // Step 3: Dijkstra Route Optimization
        System.out.println("\nSTEP 3: Finding fastest transit route from Supplier Alpha (0) to North Retail Store (3) using Dijkstra...");
        Dijkstra.PathResult routes = Dijkstra.findShortestPaths(distributionGraph, 0);
        List<Integer> path = routes.getPath(3);
        System.out.printf(" -> Route path: %s | Distance: %.1f km\n", formatPath(path), routes.dist[3]);

        // Step 4: Stock load optimization (0/1 Knapsack)
        System.out.println("\nSTEP 4: Packing transport vehicle with max capacity 20 kg using DP 0/1 Knapsack...");
        Knapsack01.StockingResult stockResult = Knapsack01.optimizeStocking(truckItems, 20);
        System.out.printf(" -> Load Selected! Maximum loaded stock value: $%.2f. Items included:\n", stockResult.maxProfit);
        for (Product p : stockResult.selectedProducts) {
            System.out.println("    * " + p.getName());
        }

        // Step 5: Promotion Scheduling (Activity Selection)
        System.out.println("\nSTEP 5: Planning launch promotions timeline (Greedy Activity Selection)...");
        List<Promotion> promos = ActivitySelection.selectMaxPromotions(promotionList);
        System.out.println(" -> Scheduled non-overlapping campaigns:");
        for (Promotion pr : promos) {
            System.out.printf("    * %s (%d:00 - %d:00 | profit: $%.1f)\n", pr.getName(), pr.getStartHour(), pr.getEndHour(), pr.getExpectedProfit());
        }

        // Step 6: Range aggregation analytics
        System.out.println("\nSTEP 6: Aggregating hourly sales volume during peak hours (10:00 to 18:00) using Segment Tree...");
        int sales = hourlySalesTree.query(10, 18);
        System.out.printf(" -> Peak sales volume: %d units sold\n", sales);

        System.out.println("\n[SIMULATOR] End-to-end retail flow complete! All DSA modules integrated perfectly.");
    }

    // --- Helper Utilities ---
    private static void printHeader(String title) {
        System.out.println("\n========================================================================");
        System.out.println(" " + title);
        System.out.println("========================================================================");
    }

    private static int readIntInput() {
        while (!scanner.hasNextInt()) {
            System.out.print("[ERROR] Please enter a valid integer: ");
            scanner.next();
        }
        return scanner.nextInt();
    }

    private static double readDoubleInput() {
        while (!scanner.hasNextDouble()) {
            System.out.print("[ERROR] Please enter a valid decimal number: ");
            scanner.next();
        }
        return scanner.nextDouble();
    }

    private static void pressEnterToContinue() {
        System.out.println("\nPress Enter to return to Main Menu...");
        try {
            System.in.read();
            scanner.nextLine(); // Clear scanner buffer
        } catch (Exception e) {
            // Ignore
        }
    }

    private static void printGraphNodes() {
        for (int i = 0; i < nodeNames.length; i++) {
            System.out.printf("  [%d] %s\n", i, nodeNames[i]);
        }
    }

    private static boolean isValidNode(int node) {
        if (node >= 0 && node < 6) return true;
        System.out.println("[ERROR] Invalid Location Node ID.");
        return false;
    }

    private static String formatPath(List<Integer> path) {
        if (path.isEmpty()) return "No Path";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < path.size(); i++) {
            sb.append(nodeNames[path.get(i)]);
            if (i < path.size() - 1) {
                sb.append(" -> ");
            }
        }
        return sb.toString();
    }
}
