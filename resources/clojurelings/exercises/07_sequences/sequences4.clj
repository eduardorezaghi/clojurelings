(ns clojurelings.sequences4
  (:require [clojure.test :refer [deftest is]]))

;; Clojure's sequence library has built-in grouping, counting, sorting, and windowing:
;; `group-by`, `frequencies`, `sort-by`, and `partition`.

;; TODO: Count how many times each word appears in `words`.
(defn word-counts [words]
  ___)

;; TODO: Group transactions by `:category` and sum `:amount` for each category.
;; Returns a map `{:food 35 :rent 1000 ...}`.
(defn totals-by-category [txs]
  ___)

;; TODO: Return sliding pairs of consecutive elements from `coll`:
;; `[1 2 3 4]` -> `[[1 2] [2 3] [3 4]]`.
(defn sliding-pairs [coll]
  ___)

;; Don't change the tests below!
(deftest grouping-and-partitioning-test
  (is (= {"a" 3 "b" 2 "c" 1}
         (word-counts ["a" "b" "a" "c" "b" "a"])))
  (is (= {:food 35 :rent 1000}
         (totals-by-category [{:category :food :amount 20}
                              {:category :rent :amount 1000}
                              {:category :food :amount 15}])))
  (is (= [[1 2] [2 3] [3 4]]
         (sliding-pairs [1 2 3 4]))))
