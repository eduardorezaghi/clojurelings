(ns clojurelings.functions4
  (:require [clojure.test :refer [deftest is]]))

(defn make-adder [n]
  (fn [x] (+ x n)))

(defn apply-twice [f x]
  (f (f x)))

(def doubled (map #(* 2 %) [1 2 3 4]))

(deftest higher-order-test
  (let [add-5 (make-adder 5)]
    (is (= 12 (add-5 7)))
    (is (= 5 (add-5 0))))
  (is (= 12 (apply-twice #(* % 2) 3)))
  (is (= "!!!" (apply-twice #(str % "!") "!")))
  (is (= [2 4 6 8] (vec doubled))))
