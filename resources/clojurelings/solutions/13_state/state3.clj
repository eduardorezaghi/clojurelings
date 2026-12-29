(ns clojurelings.state3
  (:require [clojure.test :refer [deftest is]]))

(defn transfer! [from-acc to-acc amount]
  (dosync
   (when (< @from-acc amount)
     (throw (ex-info "Insufficient funds" {:balance @from-acc :amount amount})))
   (alter from-acc - amount)
   (alter to-acc + amount)))

(deftest stm-refs-test
  (let [alice (ref 100)
        bob   (ref 50)]
    (transfer! alice bob 30)
    (is (= 70 @alice))
    (is (= 80 @bob))
    (is (thrown-with-msg? clojure.lang.ExceptionInfo #"Insufficient funds"
                          (transfer! alice bob 100)))
    (is (= 70 @alice))
    (is (= 80 @bob))))
