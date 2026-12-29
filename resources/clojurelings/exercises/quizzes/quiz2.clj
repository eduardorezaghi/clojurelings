(ns clojurelings.quiz2
  (:require [clojure.string :as str]
            [clojure.test :refer [deftest is]]))

;; Quiz 2 — Covers: Collections, Destructuring, Sequences, Threading
;;
;; Part A: `top-words`
;; Given a string `text` and positive integer `n`:
;; - Lower-case `text` and split on whitespace (`#"\s+"`)
;; - Count word frequencies
;; - Return a vector of the `n` most frequent `[word count]` pairs,
;;   ordered by count descending (break ties alphabetically by word).
(defn top-words [text n]
  ___)

;; Part B: `statement-summary`
;; Given a vector of bank transactions, each `{:status :settled|:pending :category kw :amount int}`:
;; - Keep only `:settled` transactions
;; - Return `{:total <sum of amounts> :by-category {<cat> <sum> ...}}`.
(defn statement-summary [txs]
  ___)

;; Don't change the tests below!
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
