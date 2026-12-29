(ns clojurelings.quiz2
  (:require [clojure.string :as str]
            [clojure.test :refer [deftest is]]))

(defn top-words [text n]
  (->> (str/split (str/lower-case (str/trim text)) #"\s+")
       (remove str/blank?)
       frequencies
       (sort-by (fn [[w c]] [(- c) w]))
       (take n)
       (mapv vec)))

(defn statement-summary [txs]
  (let [settled (filter #(= :settled (:status %)) txs)
        by-cat (reduce (fn [acc {:keys [category amount]}]
                         (update acc category (fnil + 0) amount))
                       {}
                       settled)]
    {:total (reduce + 0 (vals by-cat))
     :by-category by-cat}))

(deftest quiz2-test
  (is (= [["the" 3]]
         (top-words "The cat the dog THE end" 1)))
  (is (= [["a" 3] ["b" 2]]
         (top-words "a b a c b a" 2)))
  (is (= [["apple" 2] ["banana" 2]]
         (top-words "banana apple banana apple cherry" 2)))

  (is (= {:total 135 :by-category {:food 35 :books 100}}
         (statement-summary [{:status :settled :category :food  :amount 20}
                             {:status :pending :category :food  :amount 999}
                             {:status :settled :category :books :amount 100}
                             {:status :settled :category :food  :amount 15}])))
  (is (= {:total 0 :by-category {}}
         (statement-summary []))))
