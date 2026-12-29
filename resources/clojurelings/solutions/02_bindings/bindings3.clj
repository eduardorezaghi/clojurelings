(ns clojurelings.bindings3
  (:require [clojure.test :refer [deftest is]]))

(defn log-and-double [n]
  (if (pos? n)
    (do
      (println "positive")
      (* n 2))
    (do
      (println "non-positive")
      0)))

(deftest do-expression-test
  (let [out (atom nil)
        res (with-out-str (reset! out (log-and-double 4)))]
    (is (= "positive\n" res))
    (is (= 8 @out)))
  (let [out (atom nil)
        res (with-out-str (reset! out (log-and-double -2)))]
    (is (= "non-positive\n" res))
    (is (= 0 @out))))
