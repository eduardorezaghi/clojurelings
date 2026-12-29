(ns clojurelings.collections4
  (:require [clojure.test :refer [deftest is]]))

;; Clojure shines at manipulating deeply nested immutable data with
;; `get-in`, `assoc-in`, and `update-in`.

;; TODO: Extract the city from `[:customer :address :city]`, defaulting to `"Unknown"`.
(defn customer-city [order]
  ___)

;; TODO: Set `[:customer :address :zip]` to `new-zip`.
(defn set-zip [order new-zip]
  ___)

;; TODO: Increment `[:items idx :qty]` by `delta`.
(defn adjust-item-qty [order idx delta]
  ___)

;; Don't change the tests below!
(deftest nested-data-test
  (let [order {:customer {:name "Ada" :address {:city "London" :zip "SW1"}}
               :items [{:sku "A1" :qty 2} {:sku "B2" :qty 1}]}]
    (is (= "London" (customer-city order)))
    (is (= "Unknown" (customer-city {:customer {:name "Bob"}})))
    (is (= "EC1" (get-in (set-zip order "EC1") [:customer :address :zip])))
    (is (= 5 (get-in (adjust-item-qty order 0 3) [:items 0 :qty])))
    (is (= 2 (get-in order [:items 0 :qty])))))
