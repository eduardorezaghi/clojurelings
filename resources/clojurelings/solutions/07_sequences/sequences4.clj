(ns clojurelings.sequences4
  (:require [clojure.test :refer [deftest is]]))

(defn word-counts [words]
  (frequencies words))

(defn totals-by-category [txs]
  (into {}
        (map (fn [[cat items]]
               [cat (reduce + 0 (map :amount items))]))
        (group-by :category txs)))

(defn sliding-pairs [coll]
  (mapv vec (partition 2 1 coll)))

(deftest grouping-and-partitioning-test
  (is (= {"a" 3 "b" 2 "c" 1}
         (word-counts ["a" "b" "a" "c" "b" "a"])))
  (is (= {:food 35 :rent 1000}
         (totals-by-category [{:category :food :amount 20}
                              {:category :rent :amount 1000}
                              {:category :food :amount 15}])))
  (is (= [[1 2] [2 3] [3 4]]
         (sliding-pairs [1 2 3 4]))))
