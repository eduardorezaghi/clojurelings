(ns clojurelings.state4
  (:require [clojure.test :refer [deftest is]]))

(defn run-in-parallel [f x g y]
  (let [f1 (future (f x))
        f2 (future (g y))]
    [@f1 @f2]))

(defn make-lazy-once [counter]
  (delay
    (swap! counter inc)
    :computed))

(defn collect-via-agent [items]
  (let [ag (agent [])]
    (doseq [x items]
      (send ag conj x))
    (await ag)
    @ag))

(deftest concurrency-primitives-test
  (is (= [20 15] (run-in-parallel #(* 2 %) 10 #(+ 10 %) 5)))
  (let [p (promise)]
    (future (deliver p :ready))
    (is (= :ready @p)))
  (let [c (atom 0)
        d (make-lazy-once c)]
    (is (= 0 @c))
    (is (= :computed @d))
    (is (= :computed @d))
    (is (= 1 @c)))
  (is (= [1 2 3] (collect-via-agent [1 2 3]))))
