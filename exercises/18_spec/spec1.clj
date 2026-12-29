(ns clojurelings.spec1
  (:require [clojure.spec.alpha :as s]
            [clojure.test :refer [deftest is]]))

;; `clojure.spec.alpha` describes the structure of data using ordinary predicates
;; and combinators (`s/and`, `s/or`, `s/coll-of`).

;; TODO: Define these specs:
;; - `::pos-even` : an integer that is BOTH `pos?` and `even?` (using `s/and`)
;; - `::id`       : either `:num` (`int?`) OR `:str` (`string?`) (using `s/or`)
;; - `::tags`     : a vector of keywords (`s/coll-of keyword? :kind vector? :min-count 1`)
(s/def ::pos-even ___)
(s/def ::id ___)
(s/def ::tags ___)

;; Don't change the tests below!
(deftest spec-basics-test
  (is (s/valid? ::pos-even 4))
  (is (not (s/valid? ::pos-even -4)))
  (is (not (s/valid? ::pos-even 3)))
  (is (= [:num 42] (s/conform ::id 42)))
  (is (= [:str "abc"] (s/conform ::id "abc")))
  (is (= ::s/invalid (s/conform ::id :kw)))
  (is (s/valid? ::tags [:clojure :lisp]))
  (is (not (s/valid? ::tags [])))
  (is (not (s/valid? ::tags '(:clojure)))))
