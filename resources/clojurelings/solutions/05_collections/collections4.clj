(ns clojurelings.collections4
  (:require [clojure.test :refer [deftest is]]))

(defn customer-city [order]
  (get-in order [:customer :address :city] "Unknown"))

(defn set-zip [order new-zip]
  (assoc-in order [:customer :address :zip] new-zip))

(defn adjust-item-qty [order idx delta]
  (update-in order [:items idx :qty] + delta))

(deftest nested-data-test
  (let [order {:customer {:name "Ada" :address {:city "London" :zip "SW1"}}
               :items [{:sku "A1" :qty 2} {:sku "B2" :qty 1}]}]
    (is (= "London" (customer-city order)))
    (is (= "Unknown" (customer-city {:customer {:name "Bob"}})))
    (is (= "EC1" (get-in (set-zip order "EC1") [:customer :address :zip])))
    (is (= 5 (get-in (adjust-item-qty order 0 3) [:items 0 :qty])))
    (is (= 2 (get-in order [:items 0 :qty])))))
