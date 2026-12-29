(ns clojurelings.recursion3
  (:require [clojure.test :refer [deftest is]]))

(def calls (atom 0))

(def fast-double
  (memoize (fn [x]
             (swap! calls inc)
             (* 2 x))))

(declare my-odd-step)

(defn my-even-step [n]
  (if (zero? n)
    true
    #(my-odd-step (dec n))))

(defn my-odd-step [n]
  (if (zero? n)
    false
    #(my-even-step (dec n))))

(defn my-even? [n]
  (trampoline my-even-step n))

(defn my-odd? [n]
  (trampoline my-odd-step n))

(deftest memoize-and-trampoline-test
  (reset! calls 0)
  (is (= 20 (fast-double 10)))
  (is (= 20 (fast-double 10)))
  (is (= 1 @calls))
  (is (true? (my-even? 50000)))
  (is (false? (my-odd? 50000)))
  (is (true? (my-odd? 50001))))
